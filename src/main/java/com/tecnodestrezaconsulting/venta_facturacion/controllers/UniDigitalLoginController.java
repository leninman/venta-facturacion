package com.tecnodestrezaconsulting.venta_facturacion.controllers;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.dto.UniDigitalLoginResponse;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.models.UniDigitalSession;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.service.UniDigitalAuthService;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.services.UniDigitalCommercialOfficeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/test/unidigital")
public class UniDigitalLoginController {

    private final UniDigitalAuthService authService;
    private final UniDigitalCommercialOfficeService commercialOfficeService;

    @GetMapping("/login")
    public ResponseEntity<UniDigitalLoginResponse> testLogin() {

        UniDigitalSession session = authService.authenticate();

        commercialOfficeService.syncCommercialOffices(session.getAccessToken());

        UniDigitalLoginResponse response = new UniDigitalLoginResponse();

        response.setUserName(session.getUserName());
        response.setAccessToken(session.getAccessToken());
        response.setEnvironment(session.getEnvironment());
        response.setCreatedAt(session.getCreatedAt());
        response.setExpiresAt(session.getExpiresAt());
        response.setSeries(session.getSeries());
        response.setTemplates(session.getTemplates());

        return ResponseEntity.ok(response);
    }
}