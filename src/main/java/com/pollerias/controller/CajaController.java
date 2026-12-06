
package com.pollerias.controller;

import com.pollerias.entity.Caja;
import com.pollerias.service.CajaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/caja")
public class CajaController {

    private final CajaService cajaService;

    public CajaController(CajaService cajaService) {
        this.cajaService = cajaService;
    }

    @GetMapping
    public String index(Model model) {
        Caja cajaAbierta = cajaService.obtenerCajaAbiertaLocalActivo().orElse(null);
        model.addAttribute("cajaAbierta", cajaAbierta);
        if (cajaAbierta != null) {
            model.addAttribute("pagos", cajaService.listarPagosCaja(cajaAbierta.getId()));
            model.addAttribute("movimientos", cajaService.listarMovimientosCaja(cajaAbierta.getId()));
            model.addAttribute("totalesPorMedio", cajaService.calcularTotalesPorMedio(cajaAbierta.getId()));
            model.addAttribute("totalEgresos", cajaService.calcularTotalEgresos(cajaAbierta.getId()));
            model.addAttribute("saldoEfectivoEsperado", cajaService.calcularSaldoEfectivoEsperado(cajaAbierta));
        }
        model.addAttribute("historial", cajaService.listarHistorialCajas());
        return "caja/index";
    }

    @PostMapping("/abrir")
    public String abrir(@RequestParam BigDecimal saldoInicial, RedirectAttributes ra) {
        cajaService.abrirCaja(saldoInicial);
        ra.addFlashAttribute("exito", "Caja abierta correctamente.");
        return "redirect:/caja";
    }

    @PostMapping("/movimiento")
    public String movimiento(@RequestParam String tipo,
                             @RequestParam BigDecimal monto,
                             @RequestParam String motivo,
                             RedirectAttributes ra) {
        cajaService.registrarMovimientoCaja(tipo, monto, motivo);
        ra.addFlashAttribute("exito", "Movimiento de caja registrado.");
        return "redirect:/caja";
    }

    @PostMapping("/cerrar")
    public String cerrar(@RequestParam BigDecimal saldoDeclarado, RedirectAttributes ra) {
        Caja cerrada = cajaService.cerrarCaja(saldoDeclarado);
        ra.addFlashAttribute("exito", "Caja cerrada. Diferencia: S/ " + cerrada.getDiferencia());
        return "redirect:/caja";
    }
}