package com.tecnodestrezaconsulting.venta_facturacion.models;

import lombok.Data;

import java.math.BigDecimal;

/*@Data
public class InstallmentPlan {

    private int number;
    private BigDecimal amount;

    // 🔥 constructor vacío (necesario)
    public InstallmentPlan() {
    }

    // 🔥 constructor que necesitas para tu calculator
    public InstallmentPlan(int number, BigDecimal amount) {
        this.number = number;
        this.amount = amount;
    }

    public int getNumber() {
        return number;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}*/

import lombok.Data;

import java.math.BigDecimal;

@Data
public class InstallmentPlan {

    private int number;

    // 💰 monto total de la cuota
    private BigDecimal amount;

    // 🧱 capital
    private BigDecimal principal;

    // 📈 interés
    private BigDecimal interest;

    // 🔥 cargos adicionales (extraCharges distribuido)
    private BigDecimal extra;

    private BigDecimal installmentsCount;

    // 🔥 constructor vacío
    public InstallmentPlan() {
    }

    // 🔥 constructor completo
    public InstallmentPlan(int number,
                           BigDecimal amount,
                           BigDecimal principal,
                           BigDecimal interest) {
        this.number = number;
        this.amount = amount;
        this.principal = principal;
        this.interest = interest;
    }

    // 🔥 constructor opcional (compatibilidad)
    public InstallmentPlan(int number, BigDecimal amount) {
        this.number = number;
        this.amount = amount;
        this.principal = BigDecimal.ZERO;
        this.interest = BigDecimal.ZERO;
    }
}

