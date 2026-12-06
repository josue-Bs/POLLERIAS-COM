
package com.pollerias.controller;

import com.pollerias.service.AuditoriaYAlertaService;
import com.pollerias.service.DashboardService;
import com.pollerias.service.OrganizacionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final OrganizacionService organizacionService;
    private final AuditoriaYAlertaService auditoriaService;

    public DashboardController(DashboardService dashboardService, OrganizacionService organizacionService,
                               AuditoriaYAlertaService auditoriaService) {
        this.dashboardService = dashboardService;
        this.organizacionService = organizacionService;
        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    public String index(@RequestParam(required = false) Long localId,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
                        Model model) {
        model.addAllAttributes(dashboardService.obtenerIndicadores(localId, fechaInicio, fechaFin));
        model.addAttribute("localFiltroId", localId);
        model.addAttribute("locales", organizacionService.listarLocales());
        model.addAttribute("alertas", auditoriaService.listarAlertasPendientes());
        return "dashboard/index";
    }

    @PostMapping("/alertas/atender")
    public String atenderAlerta(@RequestParam Long alertaId) {
        auditoriaService.marcarAlertaAtendida(alertaId);
        return "redirect:/dashboard";
    }
}