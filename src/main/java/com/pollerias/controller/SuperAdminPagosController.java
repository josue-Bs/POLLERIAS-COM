package com.pollerias.controller;

import com.pollerias.entity.enums.MedioPago;
import com.pollerias.service.PagoSuscripcionService;
import com.pollerias.service.SuscripcionService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/superadmin/pagos")
public class SuperAdminPagosController {

    private final PagoSuscripcionService pagoService;
    private final SuscripcionService suscripcionService;

    public SuperAdminPagosController(
            PagoSuscripcionService pagoService,
            SuscripcionService suscripcionService) {

        this.pagoService = pagoService;
        this.suscripcionService = suscripcionService;
    }

    @GetMapping
    public String listar(Model model) {

        model.addAttribute("pagos", pagoService.listarPagos());
        model.addAttribute(
                "suscripciones",
                suscripcionService.listarSuscripciones()
        );
        model.addAttribute("mediosPago", MedioPago.values());

        return "superadmin/pagos";
    }

    @PostMapping("/registrar")
    public String registrar(
            @RequestParam Long suscripcionId,
            @RequestParam BigDecimal monto,
            @RequestParam MedioPago medioPago,
            @RequestParam(required = false) String referencia,
            RedirectAttributes redirectAttributes) {

        try {

            pagoService.registrarPago(
                    suscripcionId,
                    monto,
                    medioPago,
                    referencia
            );

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "El pago se registró correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/superadmin/pagos";
    }
}