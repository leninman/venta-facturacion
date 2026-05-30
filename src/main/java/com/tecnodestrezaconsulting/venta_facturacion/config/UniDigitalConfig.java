package com.tecnodestrezaconsulting.venta_facturacion.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(UniDigitalProperties.class)
public class UniDigitalConfig {

    private final UniDigitalProperties properties;

    @Bean
    public WebClient uniDigitalWebClient(WebClient.Builder builder) {

        return builder
                .baseUrl(properties.getBaseUrl())
                .defaultHeader(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON_VALUE
                )
                .build();
    }
}