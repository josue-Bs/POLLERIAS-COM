package com.pollerias.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SuscripcionScheduler {

    private final SuscripcionService suscripcionService;

    public SuscripcionScheduler(
            SuscripcionService suscripcionService) {
        this.suscripcionService = suscripcionService;
    }

    @Scheduled(
            cron = "0 0 0 * * *",
            zone = "America/Lima"
    )
    public void actualizarSuscripcionesVencidas() {

        suscripcionService.actualizarVencimientos();

    }
}