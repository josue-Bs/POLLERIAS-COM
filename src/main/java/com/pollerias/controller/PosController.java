package com.pollerias.controller;

import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.pollerias.entity.Mesa;
import com.pollerias.entity.Pedido;
import com.pollerias.entity.enums.MedioPago;
import com.pollerias.service.CajaService;
import com.pollerias.service.CatalogoYRecetaService;
import com.pollerias.service.PosService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/pos")
public class PosController {

    private final PosService posService;
    private final CatalogoYRecetaService catalogoService;
    private final CajaService cajaService;

    public PosController(PosService posService, CatalogoYRecetaService catalogoService, CajaService cajaService) {
        this.posService = posService;
        this.catalogoService = catalogoService;
        this.cajaService = cajaService;
    }

    @GetMapping
    public String mesas(Model model) {
        model.addAttribute("mesas", posService.listarMesasLocalActivo());
        model.addAttribute("todasMesas", posService.listarTodasMesasLocalActivo());
        model.addAttribute("cajaAbierta", cajaService.obtenerCajaAbiertaLocalActivo().isPresent());
        return "pos/mesas";
    }

    @PostMapping("/mesas/crear")
    @PreAuthorize("hasAnyRole('PROPIETARIO', 'ADMINISTRADOR')")
    public String crearMesa(@RequestParam Integer numero,
                            @RequestParam(defaultValue = "4") Integer capacidad,
                            RedirectAttributes ra) {
        posService.crearMesa(numero, capacidad);
        ra.addFlashAttribute("exito", "Mesa #" + numero + " creada correctamente.");
        return "redirect:/pos";
    }

    @PostMapping("/mesas/{mesaId}/editar")
    @PreAuthorize("hasAnyRole('PROPIETARIO', 'ADMINISTRADOR')")
    public String editarMesa(@PathVariable Long mesaId,
                             @RequestParam Integer numero,
                             @RequestParam Integer capacidad,
                             RedirectAttributes ra) {
        posService.editarMesa(mesaId, numero, capacidad);
        ra.addFlashAttribute("exito", "Mesa #" + numero + " actualizada correctamente.");
        return "redirect:/pos";
    }

    @PostMapping("/mesas/{mesaId}/estado-activo")
    @PreAuthorize("hasAnyRole('PROPIETARIO', 'ADMINISTRADOR')")
    public String toggleMesaActiva(@PathVariable Long mesaId, RedirectAttributes ra) {
        boolean activa = posService.toggleMesaActiva(mesaId);
        ra.addFlashAttribute("exito", activa ? "Mesa reactivada." : "Mesa desactivada correctamente.");
        return "redirect:/pos";
    }

    @GetMapping("/mesa/{mesaId}")
    public String verMesa(@PathVariable Long mesaId, Model model) {
        Mesa mesa = posService.obtenerMesaActiva(mesaId);
        Pedido pedido = posService.obtenerPedidoActivoMesa(mesaId).orElse(null);
        model.addAttribute("mesa", mesa);
        model.addAttribute("pedido", pedido);
        model.addAttribute("categorias", catalogoService.listarCategorias());
        model.addAttribute("productos", catalogoService.listarProductosDisponibles());
        model.addAttribute("mediosPago", MedioPago.values());
        model.addAttribute("cajaAbierta", cajaService.obtenerCajaAbiertaLocalActivo().isPresent());
        return "pos/pedido";
    }

    @PostMapping("/mesa/{mesaId}/agregar")
    public String agregarProducto(@PathVariable Long mesaId,
                                  @RequestParam Long productoId,
                                  @RequestParam(defaultValue = "1") int cantidad,
                                  @RequestParam(required = false) String observacion,
                                  RedirectAttributes ra) {
        posService.agregarProductoAMesa(mesaId, productoId, cantidad, observacion);
        ra.addFlashAttribute("exito", "Producto agregado al pedido.");
        return "redirect:/pos/mesa/" + mesaId;
    }

    @PostMapping("/mesa/{mesaId}/quitar")
    public String quitarDetalle(@PathVariable Long mesaId,
                                @RequestParam Long pedidoId,
                                @RequestParam Long detalleId) {
        posService.eliminarDetalleNoEnviado(pedidoId, detalleId);
        return "redirect:/pos/mesa/" + mesaId;
    }

    @PostMapping("/mesa/{mesaId}/enviar-cocina")
    public String enviarCocina(@PathVariable Long mesaId,
                               @RequestParam Long pedidoId,
                               RedirectAttributes ra) {
        posService.enviarACocina(pedidoId);
        ra.addFlashAttribute("exito", "Comanda enviada a cocina e inventario teórico actualizado.");
        return "redirect:/pos/mesa/" + mesaId;
    }

    @PostMapping("/mesa/{mesaId}/cuenta")
    public String solicitarCuenta(@PathVariable Long mesaId, RedirectAttributes ra) {
        posService.solicitarCuenta(mesaId);
        ra.addFlashAttribute("exito", "Mesa marcada como pendiente de pago.");
        return "redirect:/pos/mesa/" + mesaId;
    }

    @PostMapping("/mesa/{mesaId}/descuento")
    @PreAuthorize("hasAnyRole('PROPIETARIO', 'ADMINISTRADOR', 'CAJERO')")
    public String aplicarDescuento(@PathVariable Long mesaId,
                                   @RequestParam Long pedidoId,
                                   @RequestParam BigDecimal descuento,
                                   @RequestParam String motivo,
                                   RedirectAttributes ra) {
        posService.aplicarDescuento(pedidoId, descuento, motivo);
        ra.addFlashAttribute("exito", "Descuento aplicado y auditado.");
        return "redirect:/pos/mesa/" + mesaId;
    }

    @PostMapping("/mesa/{mesaId}/anular")
    @PreAuthorize("hasAnyRole('PROPIETARIO', 'ADMINISTRADOR', 'CAJERO')")
    public String anularPedido(@PathVariable Long mesaId,
                               @RequestParam Long pedidoId,
                               @RequestParam String motivo,
                               RedirectAttributes ra) {
        posService.anularPedido(pedidoId, motivo);
        ra.addFlashAttribute("exito", "Pedido anulado y registrado en auditoría.");
        return "redirect:/pos";
    }

    @PostMapping("/mesa/{mesaId}/cobrar")
    @PreAuthorize("hasAnyRole('PROPIETARIO', 'ADMINISTRADOR', 'CAJERO')")
    public String cobrar(@PathVariable Long mesaId,
                         @RequestParam Long pedidoId,
                         @RequestParam MedioPago medioPago,
                         RedirectAttributes ra) {
        cajaService.cobrarPedido(pedidoId, medioPago);
        ra.addFlashAttribute("exito", "Pago registrado correctamente. Mesa liberada.");
        return "redirect:/pos";
    }

    // =====================================================
// CONSULTAR PEDIDOS LISTOS PARA ENTREGAR
// =====================================================

@GetMapping("/notificaciones/pedidos-listos")
@ResponseBody
public List<Map<String, Object>> obtenerPedidosListos() {

    return posService.listarPedidosListosPendientesEntrega()
            .stream()
            .map(pedido -> {

                Map<String, Object> datos = new HashMap<>();

                datos.put("id", pedido.getId());

                datos.put(
                        "mesa",
                        pedido.getMesa().getNumero()
                );

                datos.put(
                        "fechaHora",
                        pedido.getFechaHora().toString()
                );

                return datos;
            })
            .toList();
}


// =====================================================
// CONFIRMAR ENTREGA
// =====================================================

@PostMapping("/pedido/{pedidoId}/entregar")
@ResponseBody
public ResponseEntity<Map<String, Object>> entregarPedido(
        @PathVariable Long pedidoId
) {

    Map<String, Object> respuesta = new HashMap<>();

    try {

        posService.marcarPedidoComoEntregado(pedidoId);

        respuesta.put("success", true);

        respuesta.put(
                "mensaje",
                "Pedido marcado como entregado correctamente."
        );

        return ResponseEntity.ok(respuesta);

    } catch (IllegalArgumentException | IllegalStateException e) {

        respuesta.put("success", false);

        respuesta.put("mensaje", e.getMessage());

        return ResponseEntity.badRequest().body(respuesta);
    }
}
}