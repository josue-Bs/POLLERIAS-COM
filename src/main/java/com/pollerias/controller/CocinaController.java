
package com.pollerias.controller;

import com.pollerias.service.CocinaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cocina")
public class CocinaController {

    private final CocinaService cocinaService;

    public CocinaController(CocinaService cocinaService) {
        this.cocinaService = cocinaService;
    }

    @GetMapping
    public String pantalla(Model model) {
        model.addAttribute("comandas", cocinaService.listarComandasActivas());
        return "cocina/pantalla";
    }

    @PostMapping("/comanda/{id}/avanzar")
    public String avanzarEstado(@PathVariable Long id) {
        cocinaService.avanzarEstadoComanda(id);
        return "redirect:/cocina";
    }
}