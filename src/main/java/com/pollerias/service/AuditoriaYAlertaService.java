
package com.pollerias.service;

import com.pollerias.entity.Alerta;
import com.pollerias.entity.Auditoria;
import com.pollerias.entity.Empresa;
import com.pollerias.entity.Local;
import com.pollerias.entity.Usuario;
import com.pollerias.entity.enums.TipoAlerta;
import com.pollerias.repository.AlertaRepository;
import com.pollerias.repository.AuditoriaRepository;
import com.pollerias.security.TenantSecurityService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditoriaYAlertaService {

    private final AuditoriaRepository auditoriaRepository;
    private final AlertaRepository alertaRepository;
    private final TenantSecurityService tenantSecurity;

    public AuditoriaYAlertaService(AuditoriaRepository auditoriaRepository,
                                   AlertaRepository alertaRepository,
                                   TenantSecurityService tenantSecurity) {
        this.auditoriaRepository = auditoriaRepository;
        this.alertaRepository = alertaRepository;
        this.tenantSecurity = tenantSecurity;
    }

    @Transactional
    public void registrarAuditoria(String accion, String entidad, Long entidadId, String detalle, String motivo) {
        Empresa empresa = tenantSecurity.getEmpresaActual();
        Local local = tenantSecurity.getLocalActivo();
        Usuario usuario = tenantSecurity.getUsuarioActual();

        Auditoria aud = new Auditoria();
        aud.setEmpresa(empresa);
        aud.setLocal(local);
        aud.setUsuario(usuario);
        aud.setAccion(accion);
        aud.setEntidad(entidad);
        aud.setEntidadId(entidadId);
        aud.setDetalle(detalle);
        aud.setMotivo(motivo);
        auditoriaRepository.save(aud);
    }

    @Transactional
    public void crearAlerta(Empresa empresa, Local local, TipoAlerta tipo, String mensaje) {
        Alerta alerta = new Alerta();
        alerta.setEmpresa(empresa);
        alerta.setLocal(local);
        alerta.setTipo(tipo);
        alerta.setMensaje(mensaje);
        alerta.setEstado("PENDIENTE");
        alertaRepository.save(alerta);
    }

    public List<Auditoria> listarAuditorias() {
        return auditoriaRepository.findTop50ByEmpresaIdOrderByFechaHoraDesc(
                tenantSecurity.getPrincipalActual().getEmpresaId());
    }

    public List<Alerta> listarAlertasPendientes() {
        return alertaRepository.findByEmpresaIdAndEstadoOrderByFechaHoraDesc(
                tenantSecurity.getPrincipalActual().getEmpresaId(), "PENDIENTE");
    }

    @Transactional
    public void marcarAlertaAtendida(Long alertaId) {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Alerta alerta = alertaRepository.findByIdAndEmpresaId(alertaId, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Alerta no encontrada."));
        alerta.setEstado("ATENDIDA");
        alertaRepository.save(alerta);
    }
}