package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.token_provider;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.service.UniDigitalAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UniDigitalTokenProvider {

    private final UniDigitalAuthService authService;

    public String getToken() {
        return authService.getValidToken();
    }
}
