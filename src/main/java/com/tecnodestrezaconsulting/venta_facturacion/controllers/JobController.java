package com.tecnodestrezaconsulting.venta_facturacion.controllers;


import com.tecnodestrezaconsulting.venta_facturacion.services.PenaltyJobExecutorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/jobs")
@RequiredArgsConstructor
public class JobController {

    private final PenaltyJobExecutorService executorService;

    @PostMapping("/run-penalties")
    public String runPenalties() {
        executorService.runNow();
        return "Penalty job executed successfully";
    }
}