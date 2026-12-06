
package com.pollerias.controller;

import com.pollerias.entity.enums.TipoMovimientoInventario;
import com.pollerias.service.InventarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/inventario")
public class InventarioController {

    private final InventarioService inventarioService;

    public InventarioController(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("inventarios", inventarioService.listarInventarioLocalActivo());
        model.addAttribute("insumos", inventarioService.listarInsumos());
        model.addAttribute("proveedores", inventarioService.listarProveedores());
        model.addAttribute("compras", inventarioService.listarComprasLocalActivo());
        model.addAttribute("movimientos", inventarioService.listarMovimientosLocalActivo());
        return "inventario/index";
    }

    @PostMapping("/insumos")
    public String crearInsumo(@RequestParam String nombre,
                              @RequestParam String unidadMedida,
                              @RequestParam BigDecimal stockMinimo,
                              @RequestParam BigDecimal costoInicial,
                              RedirectAttributes ra) {
        inventarioService.crearInsumo(nombre, unidadMedida, stockMinimo, costoInicial);
        ra.addFlashAttribute("exito", "Insumo creado.");
        return "redirect:/inventario";
    }

    @PostMapping("/proveedores")
    public String crearProveedor(@RequestParam String nombre,
                                 @RequestParam(required = false) String ruc,
                                 @RequestParam(required = false) String telefono,
                                 RedirectAttributes ra) {
        inventarioService.crearProveedor(nombre, ruc, telefono);
        ra.addFlashAttribute("exito", "Proveedor registrado.");
        return "redirect:/inventario";
    }

    @PostMapping("/compras")
    public String registrarCompra(@RequestParam Long proveedorId,
                                  @RequestParam Long insumoId,
                                  @RequestParam BigDecimal cantidad,
                                  @RequestParam BigDecimal costoUnitario,
                                  @RequestParam(required = false) String observacion,
                                  RedirectAttributes ra) {
        inventarioService.registrarCompra(proveedorId, insumoId, cantidad, costoUnitario, observacion);
        ra.addFlashAttribute("exito", "Compra recepcionada e inventario actualizado.");
        return "redirect:/inventario";
    }

    @PostMapping("/ajuste")
    public String registrarAjuste(@RequestParam Long insumoId,
                                  @RequestParam TipoMovimientoInventario tipo,
                                  @RequestParam BigDecimal cantidad,
                                  @RequestParam String motivo,
                                  RedirectAttributes ra) {
        inventarioService.registrarMermaOAjuste(insumoId, tipo, cantidad, motivo);
        ra.addFlashAttribute("exito", "Movimiento de inventario registrado y auditado.");
        return "redirect:/inventario";
    }

    @PostMapping("/conteo")
    public String registrarConteo(@RequestParam Long insumoId,
                                  @RequestParam BigDecimal conteoFisico,
                                  @RequestParam(required = false) String motivo,
                                  RedirectAttributes ra) {
        inventarioService.registrarConteoFisico(insumoId, conteoFisico, motivo);
        ra.addFlashAttribute("exito", "Conteo físico comparado y registrado.");
        return "redirect:/inventario";
    }
}