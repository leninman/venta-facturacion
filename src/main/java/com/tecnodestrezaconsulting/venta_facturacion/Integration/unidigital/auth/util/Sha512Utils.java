package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class Sha512Utils {

    private Sha512Utils() {
    }

    public static String hash(String value) {

        try {

            MessageDigest md =
                    MessageDigest.getInstance("SHA-512");

            byte[] digest =
                    md.digest(
                            value.getBytes(StandardCharsets.UTF_8)
                    );

            StringBuilder sb = new StringBuilder();

            for (byte b : digest) {
                sb.append(
                        String.format("%02x", b)
                );
            }

            return sb.toString();

        } catch (NoSuchAlgorithmException e) {

            throw new RuntimeException(
                    "Error generating SHA-512 hash",
                    e
            );
        }
    }
}