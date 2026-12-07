package com.pollerias.controller;

import com.pollerias.entity.enums.EstadoSuscripcion;
import com.pollerias.service.SuscripcionService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/superadmin/suscripciones")
public class SuperAdminSuscripcionesController {

    private final SuscripcionService suscripcionService;

    public SuperAdminSuscripcionesController(
            SuscripcionService suscripcionService) {
        this.suscripcionService = suscripcionService;
    }

    @GetMapping
    public String listar(Model model) {

        model.addAttribute(
                "suscripciones",
                suscripcionService.listarSuscripciones()
        );

        return "superadmin/suscripciones";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {

        model.addAttribute(
                "empresas",
                suscripcionService.listarEmpresas()
        );

        model.addAttribute(
                "planes",
                suscripcionService.listarPlanes()
        );

        model.addAttribute("fechaInicio", LocalDate.now());

        model.addAttribute(
                "fechaFin",
                LocalDate.now().plusMonths(1).minusDays(1)
        );

        return "superadmin/suscripcion-form";
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam Long empresaId,
            @RequestParam Long planId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaInicio,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaFin,

            RedirectAttributes redirectAttributes) {

        try {

            suscripcionService.crearSuscripcion(
                    empresaId,
                    planId,
                    fechaInicio,
                    fechaFin
            );

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "La suscripción se creó correctamente."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/superadmin/suscripciones";
    }

    @PostMapping("/{id}/renovar")
    public String renovar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            suscripcionService.renovarSuscripcion(id);

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "La suscripción se renovó correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/superadmin/suscripciones";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(
            @PathVariable Long id,
            @RequestParam EstadoSuscripcion estado,
            RedirectAttributes redirectAttributes) {

        try {

            suscripcionService.cambiarEstado(id, estado);

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "Se actualizó el estado de la suscripción."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/superadmin/suscripciones";
    }
}