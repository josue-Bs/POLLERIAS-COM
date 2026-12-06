
package com.pollerias.controller;

import com.pollerias.service.CatalogoYRecetaService;
import com.pollerias.service.InventarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/recetas")
public class RecetaController {

    private final CatalogoYRecetaService catalogoService;
    private final InventarioService inventarioService;

    public RecetaController(CatalogoYRecetaService catalogoService, InventarioService inventarioService) {
        this.catalogoService = catalogoService;
        this.inventarioService = inventarioService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("recetas", catalogoService.listarRecetas());
        model.addAttribute("productos", catalogoService.listarProductos());
        model.addAttribute("insumos", inventarioService.listarInsumos());
        model.addAttribute("porcionesPosibles", catalogoService.calcularPorcionesPosiblesPorReceta());
        return "recetas/index";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam Long productoId,
                          @RequestParam(defaultValue = "1") BigDecimal rendimiento,
                          @RequestParam Long insumoId,
                          @RequestParam BigDecimal cantidad,
                          RedirectAttributes ra) {
        catalogoService.agregarInsumoAReceta(productoId, rendimiento, insumoId, cantidad);
        ra.addFlashAttribute("exito", "Ficha técnica de receta actualizada.");
        return "redirect:/recetas";
    }
}