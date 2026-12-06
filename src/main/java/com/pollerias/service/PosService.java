package com.pollerias.service;

import com.pollerias.entity.*;
import com.pollerias.entity.enums.*;
import com.pollerias.repository.*;
import com.pollerias.security.TenantSecurityService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PosService {

    private final MesaRepository mesaRepository;
    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final ComandaRepository comandaRepository;
    private final InventarioService inventarioService;
    private final TenantSecurityService tenantSecurity;
    private final AuditoriaYAlertaService auditoriaService;

    private static final List<EstadoPedido> ESTADOS_ACTIVOS =
            List.of(EstadoPedido.ABIERTO, EstadoPedido.EN_COCINA, EstadoPedido.LISTO);

    public PosService(MesaRepository mesaRepository, PedidoRepository pedidoRepository,
                      ProductoRepository productoRepository, ComandaRepository comandaRepository,
                      InventarioService inventarioService, TenantSecurityService tenantSecurity,
                      AuditoriaYAlertaService auditoriaService) {
        this.mesaRepository = mesaRepository;
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.comandaRepository = comandaRepository;
        this.inventarioService = inventarioService;
        this.tenantSecurity = tenantSecurity;
        this.auditoriaService = auditoriaService;
    }

    public List<Mesa> listarMesasLocalActivo() {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Local local = tenantSecurity.getLocalActivo();
        return mesaRepository.findByEmpresaIdAndLocalIdAndActivoTrueOrderByNumeroAsc(empresaId, local.getId());
    }

    public List<Mesa> listarTodasMesasLocalActivo() {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Local local = tenantSecurity.getLocalActivo();
        return mesaRepository.findByEmpresaIdAndLocalIdOrderByNumeroAsc(empresaId, local.getId());
    }

    public Mesa obtenerMesa(Long mesaId) {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Local local = tenantSecurity.getLocalActivo();
        return mesaRepository.findByIdAndEmpresaIdAndLocalId(mesaId, empresaId, local.getId())
                .orElseThrow(() -> new IllegalArgumentException("Mesa no encontrada en el local activo."));
    }

    public Mesa obtenerMesaActiva(Long mesaId) {
        Mesa mesa = obtenerMesa(mesaId);
        if (!mesa.isActivo()) {
            throw new IllegalStateException("La mesa #" + mesa.getNumero() + " se encuentra desactivada.");
        }
        return mesa;
    }

    @Transactional
    public Mesa crearMesa(Integer numero, Integer capacidad) {
        if (numero == null || numero < 1) {
            throw new IllegalArgumentException("El número de mesa debe ser mayor o igual a 1.");
        }
        if (capacidad == null || capacidad < 1) {
            throw new IllegalArgumentException("La capacidad debe ser mayor o igual a 1.");
        }
        Empresa empresa = tenantSecurity.getEmpresaActual();
        Local local = tenantSecurity.getLocalActivo();

        if (mesaRepository.existsByEmpresaIdAndLocalIdAndNumero(empresa.getId(), local.getId(), numero)) {
            throw new IllegalArgumentException("Ya existe una mesa con el número " + numero + " en este local.");
        }

        Mesa mesa = new Mesa();
        mesa.setEmpresa(empresa);
        mesa.setLocal(local);
        mesa.setNumero(numero);
        mesa.setCapacidad(capacidad);
        mesa.setEstado(EstadoMesa.LIBRE);
        mesa.setActivo(true);
        mesa = mesaRepository.save(mesa);

        auditoriaService.registrarAuditoria("CREAR_MESA", "Mesa", mesa.getId(),
                "Mesa #" + numero + " (cap. " + capacidad + ") en " + local.getNombre(), "Configuración de salón");
        return mesa;
    }

    @Transactional
    public Mesa editarMesa(Long mesaId, Integer numero, Integer capacidad) {
        if (numero == null || numero < 1) {
            throw new IllegalArgumentException("El número de mesa debe ser mayor o igual a 1.");
        }
        if (capacidad == null || capacidad < 1) {
            throw new IllegalArgumentException("La capacidad debe ser mayor o igual a 1.");
        }
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Local local = tenantSecurity.getLocalActivo();
        Mesa mesa = obtenerMesa(mesaId);

        if (mesaRepository.existsByEmpresaIdAndLocalIdAndNumeroAndIdNot(empresaId, local.getId(), numero, mesaId)) {
            throw new IllegalArgumentException("Ya existe otra mesa con el número " + numero + " en este local.");
        }

        Integer numeroAnterior = mesa.getNumero();
        Integer capAnterior = mesa.getCapacidad();
        mesa.setNumero(numero);
        mesa.setCapacidad(capacidad);
        mesa = mesaRepository.save(mesa);

        auditoriaService.registrarAuditoria("EDITAR_MESA", "Mesa", mesa.getId(),
                "Mesa #" + numeroAnterior + " (cap. " + capAnterior + ") -> Mesa #" + numero + " (cap. " + capacidad + ")",
                "Actualización de salón");
        return mesa;
    }

    @Transactional
    public boolean toggleMesaActiva(Long mesaId) {
        Mesa mesa = obtenerMesa(mesaId);
        if (mesa.isActivo()) {
            if (mesa.getEstado() != EstadoMesa.LIBRE || obtenerPedidoActivoMesa(mesaId).isPresent()) {
                throw new IllegalStateException("No se puede desactivar una mesa ocupada o con cuenta pendiente.");
            }
            mesa.setActivo(false);
            mesaRepository.save(mesa);
            auditoriaService.registrarAuditoria("DESACTIVAR_MESA", "Mesa", mesa.getId(),
                    "Mesa #" + mesa.getNumero() + " desactivada en " + mesa.getLocal().getNombre(),
                    "Ajuste de salón");
            return false;
        } else {
            mesa.setActivo(true);
            mesaRepository.save(mesa);
            auditoriaService.registrarAuditoria("ACTIVAR_MESA", "Mesa", mesa.getId(),
                    "Mesa #" + mesa.getNumero() + " reactivada en " + mesa.getLocal().getNombre(),
                    "Ajuste de salón");
            return true;
        }
    }

    public Optional<Pedido> obtenerPedidoActivoMesa(Long mesaId) {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Local local = tenantSecurity.getLocalActivo();
        return pedidoRepository.findFirstByEmpresaIdAndLocalIdAndMesaIdAndEstadoInOrderByFechaHoraDesc(
                empresaId, local.getId(), mesaId, ESTADOS_ACTIVOS);
    }

    @Transactional
    public Pedido agregarProductoAMesa(Long mesaId, Long productoId, int cantidad, String observacion) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser al menos 1.");
        }
        Empresa empresa = tenantSecurity.getEmpresaActual();
        Local local = tenantSecurity.getLocalActivo();
        Usuario usuario = tenantSecurity.getUsuarioActual();
        Mesa mesa = obtenerMesaActiva(mesaId);
        Producto producto = productoRepository.findByIdAndEmpresaId(productoId, empresa.getId())
                .orElseThrow(() -> new IllegalArgumentException("Producto no válido."));

        if (!producto.isDisponible()) {
            throw new IllegalStateException("El producto no está disponible.");
        }

        Pedido pedido = obtenerPedidoActivoMesa(mesaId).orElseGet(() -> {
            Pedido nuevo = new Pedido();
            nuevo.setEmpresa(empresa);
            nuevo.setLocal(local);
            nuevo.setMesa(mesa);
            nuevo.setUsuario(usuario);
            nuevo.setEstado(EstadoPedido.ABIERTO);
            return nuevo;
        });

        DetallePedido det = new DetallePedido();
        det.setPedido(pedido);
        det.setProducto(producto);
        det.setCantidad(cantidad);
        det.setPrecioUnitario(producto.getPrecio());
        det.setSubtotal(producto.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
        det.setObservacion(observacion);
        det.setEnviadoCocina(false);

        pedido.getDetalles().add(det);
        pedido.recalcularTotales();
        pedido = pedidoRepository.save(pedido);

        if (mesa.getEstado() == EstadoMesa.LIBRE) {
            mesa.setEstado(EstadoMesa.OCUPADA);
            mesaRepository.save(mesa);
        }
        return pedido;
    }

    @Transactional
    public void eliminarDetalleNoEnviado(Long pedidoId, Long detalleId) {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Local local = tenantSecurity.getLocalActivo();
        Pedido pedido = pedidoRepository.findByIdAndEmpresaIdAndLocalId(pedidoId, empresaId, local.getId())
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));

        DetallePedido det = pedido.getDetalles().stream()
                .filter(d -> d.getId().equals(detalleId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Detalle no encontrado."));

        if (det.isEnviadoCocina()) {
            throw new IllegalStateException("No se puede quitar un ítem ya enviado a cocina; use Anulación.");
        }
        pedido.getDetalles().remove(det);
        pedido.recalcularTotales();
        pedidoRepository.save(pedido);
    }

    @Transactional
    public void enviarACocina(Long pedidoId) {
        Empresa empresa = tenantSecurity.getEmpresaActual();
        Local local = tenantSecurity.getLocalActivo();
        Usuario usuario = tenantSecurity.getUsuarioActual();
        Pedido pedido = pedidoRepository.findByIdAndEmpresaIdAndLocalId(pedidoId, empresa.getId(), local.getId())
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));

        List<DetallePedido> pendientes = pedido.getDetalles().stream()
                .filter(d -> !d.isEnviadoCocina())
                .toList();

        if (pendientes.isEmpty()) {
            throw new IllegalStateException("No hay ítems nuevos por enviar a cocina.");
        }

        for (DetallePedido d : pendientes) {
            d.setEnviadoCocina(true);
            inventarioService.descontarConsumoTeorico(empresa, local, usuario, d.getProducto(), d.getCantidad(), pedido.getId());
        }

        pedido.setEstado(EstadoPedido.EN_COCINA);
        pedidoRepository.save(pedido);

        Comanda comanda = comandaRepository.findByPedidoId(pedido.getId()).orElseGet(() -> {
            Comanda c = new Comanda();
            c.setEmpresa(empresa);
            c.setLocal(local);
            c.setPedido(pedido);
            return c;
        });
        comanda.setEstado(EstadoComanda.RECIBIDO);
        comanda.setFechaHora(LocalDateTime.now());
        comandaRepository.save(comanda);
    }

    @Transactional
    public void solicitarCuenta(Long mesaId) {
        Mesa mesa = obtenerMesaActiva(mesaId);
        mesa.setEstado(EstadoMesa.PENDIENTE_PAGO);
        mesaRepository.save(mesa);
    }

    @Transactional
    public void aplicarDescuento(Long pedidoId, BigDecimal descuento, String motivo) {
        if (descuento == null || descuento.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Descuento inválido.");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Debe indicar un motivo para aplicar un descuento.");
        }
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Local local = tenantSecurity.getLocalActivo();
        Pedido pedido = pedidoRepository.findByIdAndEmpresaIdAndLocalId(pedidoId, empresaId, local.getId())
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));

        pedido.setDescuento(descuento);
        pedido.setMotivoDescuento(motivo);
        pedido.recalcularTotales();
        pedidoRepository.save(pedido);

        auditoriaService.registrarAuditoria("DESCUENTO_PEDIDO", "Pedido", pedido.getId(),
                "Mesa " + pedido.getMesa().getNumero() + " | Descuento S/ " + descuento, motivo);
    }

    @Transactional
    public void anularPedido(Long pedidoId, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo de anulación es obligatorio.");
        }
        Empresa empresa = tenantSecurity.getEmpresaActual();
        Local local = tenantSecurity.getLocalActivo();
        Pedido pedido = pedidoRepository.findByIdAndEmpresaIdAndLocalId(pedidoId, empresa.getId(), local.getId())
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));

        pedido.setEstado(EstadoPedido.ANULADO);
        pedido.setMotivoAnulacion(motivo);
        pedidoRepository.save(pedido);

        Mesa mesa = pedido.getMesa();
        mesa.setEstado(EstadoMesa.LIBRE);
        mesaRepository.save(mesa);

        auditoriaService.registrarAuditoria("ANULAR_PEDIDO", "Pedido", pedido.getId(),
                "Mesa " + mesa.getNumero() + " | Total anulado S/ " + pedido.getTotal(), motivo);
        auditoriaService.crearAlerta(empresa, local, TipoAlerta.ANULACION,
                "Pedido #" + pedido.getId() + " anulado en " + local.getNombre() + " (S/ " + pedido.getTotal() + "). Motivo: " + motivo);
    }

    // =====================================================
// NOTIFICACIONES DE PEDIDOS LISTOS
// =====================================================

public List<Pedido> listarPedidosListosPendientesEntrega() {

    Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();

    Local local = tenantSecurity.getLocalActivo();

    return pedidoRepository
            .findByEmpresaIdAndLocalIdAndEstadoAndEntregadoFalseOrderByFechaHoraAsc(
                    empresaId,
                    local.getId(),
                    EstadoPedido.LISTO
            );
}


// =====================================================
// CONFIRMAR ENTREGA DEL PEDIDO
// =====================================================

@Transactional
public void marcarPedidoComoEntregado(Long pedidoId) {

    Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();

    Local local = tenantSecurity.getLocalActivo();

    Pedido pedido = pedidoRepository
            .findByIdAndEmpresaIdAndLocalId(
                    pedidoId,
                    empresaId,
                    local.getId()
            )
            .orElseThrow(() ->
                    new IllegalArgumentException("Pedido no encontrado en este local.")
            );

    pedido.marcarComoEntregado();

    pedidoRepository.save(pedido);

    auditoriaService.registrarAuditoria(
            "ENTREGAR_PEDIDO",
            "Pedido",
            pedido.getId(),
            "Pedido entregado | Mesa " + pedido.getMesa().getNumero(),
            "Entrega confirmada desde el POS"
    );
}
}