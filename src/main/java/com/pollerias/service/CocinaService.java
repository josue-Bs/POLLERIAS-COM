
package com.pollerias.service;

import com.pollerias.entity.Comanda;
import com.pollerias.entity.Local;
import com.pollerias.entity.Pedido;
import com.pollerias.entity.enums.EstadoComanda;
import com.pollerias.entity.enums.EstadoPedido;
import com.pollerias.entity.enums.TipoAlerta;
import com.pollerias.repository.ComandaRepository;
import com.pollerias.repository.PedidoRepository;
import com.pollerias.security.TenantSecurityService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CocinaService {

    private final ComandaRepository comandaRepository;
    private final PedidoRepository pedidoRepository;
    private final TenantSecurityService tenantSecurity;
    private final AuditoriaYAlertaService auditoriaService;

    public CocinaService(ComandaRepository comandaRepository, PedidoRepository pedidoRepository,
                         TenantSecurityService tenantSecurity, AuditoriaYAlertaService auditoriaService) {
        this.comandaRepository = comandaRepository;
        this.pedidoRepository = pedidoRepository;
        this.tenantSecurity = tenantSecurity;
        this.auditoriaService = auditoriaService;
    }

    public List<Comanda> listarComandasActivas() {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Local local = tenantSecurity.getLocalActivo();
        return comandaRepository.findByEmpresaIdAndLocalIdAndEstadoInOrderByPrioridadDescFechaHoraAsc(
                empresaId, local.getId(),
                List.of(EstadoComanda.RECIBIDO, EstadoComanda.EN_PREPARACION, EstadoComanda.LISTO));
    }

    @Transactional
    public void avanzarEstadoComanda(Long comandaId) {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Local local = tenantSecurity.getLocalActivo();
        Comanda comanda = comandaRepository.findByIdAndEmpresaIdAndLocalId(comandaId, empresaId, local.getId())
                .orElseThrow(() -> new IllegalArgumentException("Comanda no encontrada en este local."));

        if (comanda.getEstado() == EstadoComanda.RECIBIDO) {
            comanda.setEstado(EstadoComanda.EN_PREPARACION);
            comanda.setFechaInicioPrep(LocalDateTime.now());
        } else if (comanda.getEstado() == EstadoComanda.EN_PREPARACION) {
            comanda.setEstado(EstadoComanda.LISTO);
            comanda.setFechaListo(LocalDateTime.now());

            Pedido pedido = comanda.getPedido();
            if (pedido.getEstado() == EstadoPedido.EN_COCINA) {
                pedido.setEstado(EstadoPedido.LISTO);
                pedidoRepository.save(pedido);
            }

            if (comanda.getMinutosTranscurridos() >= 20) {
                auditoriaService.crearAlerta(comanda.getEmpresa(), local, TipoAlerta.DEMORA_COCINA,
                        "Demora en cocina en " + local.getNombre() + ": Comanda #" + comanda.getId()
                                + " (Mesa " + pedido.getMesa().getNumero() + ") tardó "
                                + comanda.getMinutosTranscurridos() + " min.");
            }
        }
        comandaRepository.save(comanda);
    }
}