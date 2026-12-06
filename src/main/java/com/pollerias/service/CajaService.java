
package com.pollerias.service;

import com.pollerias.entity.*;
import com.pollerias.entity.enums.*;
import com.pollerias.repository.*;
import com.pollerias.security.TenantSecurityService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CajaService {

    private final CajaRepository cajaRepository;
    private final PagoRepository pagoRepository;
    private final MovimientoCajaRepository movimientoCajaRepository;
    private final PedidoRepository pedidoRepository;
    private final MesaRepository mesaRepository;
    private final TenantSecurityService tenantSecurity;
    private final AuditoriaYAlertaService auditoriaService;

    public CajaService(CajaRepository cajaRepository, PagoRepository pagoRepository,
                       MovimientoCajaRepository movimientoCajaRepository, PedidoRepository pedidoRepository,
                       MesaRepository mesaRepository, TenantSecurityService tenantSecurity,
                       AuditoriaYAlertaService auditoriaService) {
        this.cajaRepository = cajaRepository;
        this.pagoRepository = pagoRepository;
        this.movimientoCajaRepository = movimientoCajaRepository;
        this.pedidoRepository = pedidoRepository;
        this.mesaRepository = mesaRepository;
        this.tenantSecurity = tenantSecurity;
        this.auditoriaService = auditoriaService;
    }

    public Optional<Caja> obtenerCajaAbiertaLocalActivo() {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Local local = tenantSecurity.getLocalActivo();
        return cajaRepository.findFirstByEmpresaIdAndLocalIdAndEstadoOrderByFechaAperturaDesc(
                empresaId, local.getId(), EstadoCaja.ABIERTA);
    }

    public List<Caja> listarHistorialCajas() {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Local local = tenantSecurity.getLocalActivo();
        return cajaRepository.findTop20ByEmpresaIdAndLocalIdOrderByFechaAperturaDesc(empresaId, local.getId());
    }

    public List<Pago> listarPagosCaja(Long cajaId) {
        return pagoRepository.findByCajaIdOrderByFechaHoraDesc(cajaId);
    }

    public List<MovimientoCaja> listarMovimientosCaja(Long cajaId) {
        return movimientoCajaRepository.findByCajaIdOrderByFechaHoraDesc(cajaId);
    }

    public Map<MedioPago, BigDecimal> calcularTotalesPorMedio(Long cajaId) {
        Map<MedioPago, BigDecimal> mapa = new EnumMap<>(MedioPago.class);
        for (MedioPago mp : MedioPago.values()) {
            mapa.put(mp, BigDecimal.ZERO);
        }
        for (Pago p : pagoRepository.findByCajaIdOrderByFechaHoraDesc(cajaId)) {
            mapa.put(p.getMedioPago(), mapa.get(p.getMedioPago()).add(p.getMonto()));
        }
        return mapa;
    }

    public BigDecimal calcularTotalEgresos(Long cajaId) {
        return movimientoCajaRepository.findByCajaIdOrderByFechaHoraDesc(cajaId).stream()
                .map(MovimientoCaja::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calcularSaldoEfectivoEsperado(Caja caja) {
        BigDecimal ingresosEfectivo = calcularTotalesPorMedio(caja.getId()).getOrDefault(MedioPago.EFECTIVO, BigDecimal.ZERO);
        BigDecimal egresos = calcularTotalEgresos(caja.getId());
        return caja.getSaldoInicial().add(ingresosEfectivo).subtract(egresos);
    }

    @Transactional
    public Caja abrirCaja(BigDecimal saldoInicial) {
        if (saldoInicial == null || saldoInicial.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El saldo inicial no puede ser negativo.");
        }
        if (obtenerCajaAbiertaLocalActivo().isPresent()) {
            throw new IllegalStateException("Ya existe una caja abierta en este local.");
        }
        Empresa empresa = tenantSecurity.getEmpresaActual();
        Local local = tenantSecurity.getLocalActivo();
        Usuario usuario = tenantSecurity.getUsuarioActual();

        Caja caja = new Caja();
        caja.setEmpresa(empresa);
        caja.setLocal(local);
        caja.setUsuarioApertura(usuario);
        caja.setSaldoInicial(saldoInicial);
        caja.setEstado(EstadoCaja.ABIERTA);
        caja = cajaRepository.save(caja);

        auditoriaService.registrarAuditoria("APERTURA_CAJA", "Caja", caja.getId(),
                "Saldo inicial S/ " + saldoInicial, "Inicio de turno");
        return caja;
    }

    @Transactional
    public void registrarMovimientoCaja(String tipo, BigDecimal monto, String motivo) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero.");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo del retiro/egreso es obligatorio.");
        }
        Caja caja = obtenerCajaAbiertaLocalActivo()
                .orElseThrow(() -> new IllegalStateException("Debe abrir caja antes de registrar egresos."));

        MovimientoCaja mov = new MovimientoCaja();
        mov.setEmpresa(caja.getEmpresa());
        mov.setLocal(caja.getLocal());
        mov.setCaja(caja);
        mov.setUsuario(tenantSecurity.getUsuarioActual());
        mov.setTipo(tipo);
        mov.setMonto(monto);
        mov.setMotivo(motivo);
        movimientoCajaRepository.save(mov);

        auditoriaService.registrarAuditoria("MOVIMIENTO_CAJA_" + tipo, "Caja", caja.getId(),
                "Monto S/ " + monto, motivo);
    }

    @Transactional
    public void cobrarPedido(Long pedidoId, MedioPago medioPago) {
        Empresa empresa = tenantSecurity.getEmpresaActual();
        Local local = tenantSecurity.getLocalActivo();
        Caja caja = obtenerCajaAbiertaLocalActivo()
                .orElseThrow(() -> new IllegalStateException("No hay caja abierta en este local. Abra caja para cobrar."));

        Pedido pedido = pedidoRepository.findByIdAndEmpresaIdAndLocalId(pedidoId, empresa.getId(), local.getId())
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));

        if (pedido.getEstado() == EstadoPedido.PAGADO || pedido.getEstado() == EstadoPedido.ANULADO) {
            throw new IllegalStateException("El pedido ya fue cerrado.");
        }
        if (pedido.getDetalles().isEmpty()) {
            throw new IllegalStateException("No se puede cobrar un pedido sin productos.");
        }

        Pago pago = new Pago();
        pago.setEmpresa(empresa);
        pago.setLocal(local);
        pago.setCaja(caja);
        pago.setPedido(pedido);
        pago.setMonto(pedido.getTotal());
        pago.setMedioPago(medioPago);
        pagoRepository.save(pago);

        pedido.setEstado(EstadoPedido.PAGADO);
        pedidoRepository.save(pedido);

        Mesa mesa = pedido.getMesa();
        mesa.setEstado(EstadoMesa.LIBRE);
        mesaRepository.save(mesa);
    }

    @Transactional
    public Caja cerrarCaja(BigDecimal saldoDeclarado) {
        if (saldoDeclarado == null || saldoDeclarado.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El saldo declarado no puede ser negativo.");
        }
        Caja caja = obtenerCajaAbiertaLocalActivo()
                .orElseThrow(() -> new IllegalStateException("No existe una caja abierta para cerrar."));

        BigDecimal esperado = calcularSaldoEfectivoEsperado(caja);
        BigDecimal diferencia = saldoDeclarado.subtract(esperado);

        caja.setUsuarioCierre(tenantSecurity.getUsuarioActual());
        caja.setFechaCierre(LocalDateTime.now());
        caja.setSaldoEsperado(esperado);
        caja.setSaldoDeclarado(saldoDeclarado);
        caja.setDiferencia(diferencia);
        caja.setEstado(EstadoCaja.CERRADA);
        caja = cajaRepository.save(caja);

        auditoriaService.registrarAuditoria("CIERRE_CAJA", "Caja", caja.getId(),
                "Esperado S/ " + esperado + " | Declarado S/ " + saldoDeclarado + " | Dif S/ " + diferencia,
                "Cierre de turno");

        if (diferencia.compareTo(BigDecimal.ZERO) != 0) {
            auditoriaService.crearAlerta(caja.getEmpresa(), caja.getLocal(), TipoAlerta.DIFERENCIA_CAJA,
                    "Diferencia en cierre de caja #" + caja.getId() + " (" + caja.getLocal().getNombre()
                            + "): S/ " + diferencia);
        }
        return caja;
    }
}