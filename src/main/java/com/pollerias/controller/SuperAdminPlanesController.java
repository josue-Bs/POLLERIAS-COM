package com.pollerias.controller;

import com.pollerias.entity.Plan;
import com.pollerias.security.superadmin.SuperAdminPlanesService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/superadmin/planes")
public class SuperAdminPlanesController {

    private final SuperAdminPlanesService planesService;

    public SuperAdminPlanesController(
            SuperAdminPlanesService planesService) {
        this.planesService = planesService;
    }

    @GetMapping
    public String listar(Model model) {

        model.addAttribute("planes", planesService.listarPlanes());
        model.addAttribute("plan", new Plan());
        model.addAttribute("titulo", "Gestión de planes");

        return "superadmin/planes";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        model.addAttribute("plan", new Plan());
        model.addAttribute("titulo", "Registrar plan");

        return "superadmin/plan-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {

        model.addAttribute("plan", planesService.obtenerPlan(id));
        model.addAttribute("titulo", "Editar plan");

        return "superadmin/plan-form";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Plan plan,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            planesService.guardarPlan(plan);

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "El plan se guardó correctamente."
            );

            return "redirect:/superadmin/planes";

        } catch (IllegalArgumentException e) {

            model.addAttribute("plan", plan);
            model.addAttribute(
                    "titulo",
                    plan.getId() == null
                            ? "Registrar plan"
                            : "Editar plan"
            );
            model.addAttribute("error", e.getMessage());

            return "superadmin/plan-form";
        }
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        planesService.cambiarEstado(id);

        redirectAttributes.addFlashAttribute(
                "exito",
                "Se actualizó el estado del plan."
        );

        return "redirect:/superadmin/planes";
    }
}