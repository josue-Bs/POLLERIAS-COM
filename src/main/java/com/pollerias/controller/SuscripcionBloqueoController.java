package com.pollerias.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SuscripcionBloqueoController {

    @GetMapping("/suscripcion-vencida")
    public String suscripcionVencida(Model model) {

        model.addAttribute(
                "titulo",
                "Servicio temporalmente suspendido"
        );

        model.addAttribute(
                "mensaje",
                "Tu empresa no tiene una suscripción activa. "
                        + "Contacta con el administrador de POLLERIAS.COM "
                        + "para renovar o reactivar tu servicio."
        );

        return "suscripcion-vencida";
    }
}