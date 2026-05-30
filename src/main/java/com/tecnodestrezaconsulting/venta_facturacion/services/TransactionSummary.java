package com.tecnodestrezaconsulting.venta_facturacion.services;

import java.math.BigDecimal;
import java.util.Map;

/*public record TransactionSummary(
        boolean hasUsdTransaction,
        BigDecimal igtfTotal,
        BigDecimal netPaidTotal,
        Map<Integer, BigDecimal> igtfByIndex
) {}*/

public record TransactionSummary(
        boolean hasUsdTransaction,
        BigDecimal igtfBaseTotal,
        BigDecimal igtfTotal,
        Map<Integer, BigDecimal> igtfByIndex
) {}
