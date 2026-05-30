package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.client;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.service.UniDigitalAuthService;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.token_provider.UniDigitalTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class UniDigitalClient {

    private final WebClient uniDigitalWebClient;

    private final UniDigitalAuthService authService;

    private final UniDigitalTokenProvider tokenProvider;


    public <T> T post(
            String uri,
            Object body,
            Class<T> responseType
    ) {

        return uniDigitalWebClient
                .post()
                .uri(uri)
                .header(
                        HttpHeaders.AUTHORIZATION,
                        //"Bearer " + authService.getValidToken()
                        "Bearer " + tokenProvider.getToken()
                )
                .bodyValue(body)
                .retrieve()
                .onStatus(
                        status -> status.is4xxClientError() || status.is5xxServerError(),
                        response -> response.bodyToMono(String.class)
                                .doOnNext(errorBody ->
                                        System.out.println("🔥 UNIDIGITAL ERROR BODY: " + errorBody)
                                )
                                .flatMap(errorBody ->
                                        Mono.error(new RuntimeException(errorBody))
                                )
                )
                .bodyToMono(responseType)
                .block();
    }

    public <T> T get(
            String uri,
            Class<T> responseType
    ) {

        return uniDigitalWebClient
                .get()
                .uri(uri)
                .header(
                        HttpHeaders.AUTHORIZATION,
                       // "Bearer " + authService.getValidToken()
                        "Bearer " + tokenProvider.getToken()
                )
                .retrieve()
                .bodyToMono(responseType)
                .block();
    }


}