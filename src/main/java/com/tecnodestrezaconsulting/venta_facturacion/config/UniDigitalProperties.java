package com.tecnodestrezaconsulting.venta_facturacion.config;


import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "unidigital")
public class UniDigitalProperties {

    private String baseUrl;

    private String username;

    private String password;
}