package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UniDigitalLoginRequest {

    @JsonProperty("UserName")
    private String userName;

    @JsonProperty("Password")
    private String password;
}
