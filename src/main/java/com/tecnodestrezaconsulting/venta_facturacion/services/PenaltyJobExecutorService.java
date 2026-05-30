package com.tecnodestrezaconsulting.venta_facturacion.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PenaltyJobExecutorService {

    private final DailyPenaltyJob dailyPenaltyJob;

    @Transactional
    public void runNow() {
        try {
            dailyPenaltyJob.generatePenalties();
        } catch (Exception e) {
            throw new RuntimeException("ERROR_EXECUTING_PENALTY_JOB", e);
        }
    }
}
