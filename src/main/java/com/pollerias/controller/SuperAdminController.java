package com.pollerias.controller;

import com.pollerias.entity.Empresa;
import com.pollerias.security.superadmin.SuperAdminDashboardService;
import com.pollerias.security.superadmin.SuperAdminEmpresasService;
import com.pollerias.security.superadmin.SuperAdminDirectorioService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/superadmin")
public class SuperAdminController {

    private final SuperAdminDashboardService dashboardService;
    private final SuperAdminEmpresasService empresasService;
    private final SuperAdminDirectorioService directorioService;

    public SuperAdminController(
            SuperAdminDashboardService dashboardService,
            SuperAdminEmpresasService empresasService,
            SuperAdminDirectorioService directorioService
    ) {
        this.dashboardService = dashboardService;
        this.empresasService = empresasService;
        this.directorioService = directorioService;
    }

    @GetMapping("/login")
    public String login() {
        return "superadmin/login";
    }

    @GetMapping({"", "/"})
public String dashboard(Model model) {

    model.addAttribute(
            "totalEmpresas",
            dashboardService.obtenerTotalEmpresas()
    );

    model.addAttribute(
            "empresasActivas",
            dashboardService.obtenerEmpresasActivas()
    );

    model.addAttribute(
            "totalUsuarios",
            dashboardService.obtenerTotalUsuarios()
    );

    model.addAttribute(
            "totalLocales",
            dashboardService.obtenerTotalLocales()
    );

    model.addAttribute(
            "suscripcionesVencidas",
            dashboardService.obtenerSuscripcionesVencidas()
    );

    model.addAttribute(
            "ingresosMes",
            dashboardService.obtenerIngresosDelMes()
    );

    model.addAttribute(
            "totalPagos",
            dashboardService.obtenerTotalPagos()
    );

    model.addAttribute(
            "proximosVencimientos",
            dashboardService.obtenerProximosVencimientos()
    );

    model.addAttribute(
            "ultimosPagos",
            dashboardService.obtenerUltimosPagos()
    );

    return "superadmin/dashboard";
}

    @GetMapping("/empresas")
    public String empresas(
            @RequestParam(required = false) String busqueda,
            Model model
    ) {

        model.addAttribute(
                "empresas",
                empresasService.listarEmpresas(busqueda)
        );

        model.addAttribute("busqueda", busqueda);
        model.addAttribute("empresasService", empresasService);

        return "superadmin/empresas";
    }

    @GetMapping("/empresas/{id}")
    public String detalleEmpresa(
            @PathVariable Long id,
            Model model
    ) {

        Empresa empresa = empresasService.obtenerEmpresa(id);

        model.addAttribute("empresa", empresa);
        model.addAttribute("totalUsuarios",
                empresasService.contarUsuarios(id));
        model.addAttribute("totalLocales",
                empresasService.contarLocales(id));

        return "superadmin/empresa-detalle";
    }

    @GetMapping("/usuarios")
    public String usuarios(
            @RequestParam(required = false) String busqueda,
            Model model
    ) {

        model.addAttribute(
                "usuarios",
                directorioService.buscarUsuarios(busqueda)
        );

        model.addAttribute("busqueda", busqueda);

        return "superadmin/usuarios";
    }

    @GetMapping("/locales")
    public String locales(
            @RequestParam(required = false) String busqueda,
            Model model
    ) {

        model.addAttribute(
                "locales",
                directorioService.buscarLocales(busqueda)
        );

        model.addAttribute("busqueda", busqueda);

        return "superadmin/locales";
    }
}
