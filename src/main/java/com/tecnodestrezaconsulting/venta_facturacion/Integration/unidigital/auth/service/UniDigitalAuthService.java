package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.service;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.dto.UniDigitalLoginRequest;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.dto.UniDigitalLoginResponse;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.models.UniDigitalSession;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.exception.UniDigitalAuthenticationException;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.models.UniDigitalSeries;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.models.UniDigitalTemplate;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.repo.UniDigitalSeriesRepository;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.repo.UniDigitalSessionRepository;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.repo.UniDigitalTemplateRepository;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.util.Sha512Utils;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.services.UniDigitalCommercialOfficeService;
import com.tecnodestrezaconsulting.venta_facturacion.config.UniDigitalProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.*;

@Service
@RequiredArgsConstructor
public class UniDigitalAuthService {

    private final WebClient uniDigitalWebClient;
    private final UniDigitalProperties properties;

    private final UniDigitalSessionRepository sessionRepository;
    private final UniDigitalSeriesRepository seriesRepository;
    private final UniDigitalTemplateRepository templateRepository;
    private final UniDigitalCommercialOfficeService commercialOfficeService;

    private volatile UniDigitalSession sessionCache;
    private volatile String hashedPassword;

    // =========================================================
    // AUTH
    // =========================================================
    @Transactional
    public synchronized UniDigitalSession authenticate() {

        if (hashedPassword == null) {
            hashedPassword = Sha512Utils.hash(properties.getPassword());
        }

        UniDigitalLoginRequest request =
                UniDigitalLoginRequest.builder()
                        .userName(properties.getUsername())
                        .password(hashedPassword)
                        .build();

        UniDigitalLoginResponse response =
                uniDigitalWebClient
                        .post()
                        .uri("/user/login")
                        .bodyValue(request)
                        .retrieve()
                        .bodyToMono(UniDigitalLoginResponse.class)
                        .block();

        if (response == null || response.getAccessToken() == null) {
            throw new UniDigitalAuthenticationException("Failed authentication with UniDigital");
        }

        System.out.println("========== UNIDIGITAL LOGIN RESPONSE ==========");
        System.out.println("userName: " + request.getUserName());
        System.out.println("accessToken: " + response.getAccessToken());
        System.out.println("environment: " + response.getEnvironment());
        System.out.println("series: " + response.getSeries());
        System.out.println("templates: " + response.getTemplates());
        System.out.println("information: " + response.getInformation());
        System.out.println("RefreshToken: "+response.getRefreshToken());
        System.out.println("===============================================");

        if (response == null) {
            throw new UniDigitalAuthenticationException(
                    "UniDigital response is NULL (check request / endpoint / credentials)"
            );
        }

        if (response.getAccessToken() == null) {
            throw new UniDigitalAuthenticationException(
                    "UniDigital authentication failed: accessToken is NULL. Full response: " + response
            );
        }

        // =========================================================
        // 1. SESSION ENTITY (CORRECTO)
        // =========================================================
        com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.models.UniDigitalSession sessionEntity =
                new com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.models.UniDigitalSession();

        sessionEntity.setUserName(request.getUserName());
        sessionEntity.setAccessToken(response.getAccessToken());
        sessionEntity.setEnvironment(response.getEnvironment());
        sessionEntity.setCreatedAt(LocalDateTime.now());
        sessionEntity.setExpiresAt(
                LocalDateTime.now().plusHours(8)
        );

        sessionEntity = sessionRepository.save(sessionEntity);

        final UniDigitalSession finalSession =
                sessionEntity;

        // =========================================================
        // 2. SERIES
        // =========================================================
        if (response.getSeries() != null) {
            response.getSeries().forEach(s -> {
                UniDigitalSeries entity =
                        seriesRepository.findByStrongId(s.getStrongId())
                                .orElse(new UniDigitalSeries());

                entity.setName(s.getName());
                entity.setStrongId(s.getStrongId());
                entity.setMailTemplateFile(s.getMailTemplateFile());
                entity.setSession(finalSession);

                seriesRepository.save(entity);
            });
        }

        // =========================================================
        // 3. TEMPLATES
        // =========================================================
        if (response.getTemplates() != null) {
            response.getTemplates().forEach(t -> {
                UniDigitalTemplate entity =
                        templateRepository.findByName(t.getName())
                                .orElse(new UniDigitalTemplate());

                entity.setName(t.getName());
                entity.setDescription(t.getDescription());
                entity.setCreated(t.getCreated());
                entity.setSession(finalSession);

                templateRepository.save(entity);
            });
        }

        // =========================================================
        // 4. CACHE DTO (SOLO MEMORIA)
        // =========================================================
        UniDigitalSession cache = new UniDigitalSession();
        cache.setUserName(request.getUserName());
        cache.setAccessToken(response.getAccessToken());
        cache.setEnvironment(response.getEnvironment());
        cache.setCreatedAt(LocalDateTime.now());

        cache.setExpiresAt(
                LocalDateTime.now().plusSeconds(8 * 60 * 60 - 300)
        );

        cache.setSeries(response.getSeries());
        cache.setTemplates(response.getTemplates());

        this.sessionCache = cache;



        return cache;
    }

    // =========================================================
    // TOKEN
    // =========================================================


    public String getValidToken() {

        if (sessionCache == null ||
                sessionCache.getExpiresAt() == null ||
                LocalDateTime.now().isAfter(sessionCache.getExpiresAt())) {

            authenticate();
        }

        return sessionCache.getAccessToken();
    }

    // =========================================================
    // SESSION
    // =========================================================


    public UniDigitalSession getSession() {

        if (sessionCache == null ||
                sessionCache.getExpiresAt() == null ||
                LocalDateTime.now().isAfter(sessionCache.getExpiresAt())) {

            authenticate();
        }

        return sessionCache;
    }



    // =========================================================
    // SERIES LOOKUP
    // =========================================================
    public String getSeriesStrongId(String seriesName) {
        return getSession()
                .getSeries()
                .stream()
                .filter(s -> s.getName().equalsIgnoreCase(seriesName))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Series not found: " + seriesName))
                .getStrongId();
    }
}