
package com.pollerias.security;

import com.pollerias.entity.Empresa;
import com.pollerias.entity.Local;
import com.pollerias.entity.Usuario;
import com.pollerias.entity.enums.RolNombre;
import com.pollerias.repository.EmpresaRepository;
import com.pollerias.repository.LocalRepository;
import com.pollerias.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class TenantSecurityService {

    private final EmpresaRepository empresaRepository;
    private final LocalRepository localRepository;
    private final UsuarioRepository usuarioRepository;

    public TenantSecurityService(EmpresaRepository empresaRepository,
                                 LocalRepository localRepository,
                                 UsuarioRepository usuarioRepository) {
        this.empresaRepository = empresaRepository;
        this.localRepository = localRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public UsuarioPrincipal getPrincipalActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UsuarioPrincipal principal)) {
            throw new AccessDeniedException("Sesión no autenticada.");
        }
        return principal;
    }

    public Empresa getEmpresaActual() {
        Long empresaId = getPrincipalActual().getEmpresaId();
        return empresaRepository.findById(empresaId)
                .orElseThrow(() -> new AccessDeniedException("Empresa no válida."));
    }

    public Local getLocalActivo() {
        UsuarioPrincipal p = getPrincipalActual();
        if (p.getLocalId() == null) {
            throw new AccessDeniedException("No hay local activo asignado en la sesión.");
        }
        return localRepository.findByIdAndEmpresaId(p.getLocalId(), p.getEmpresaId())
                .orElseThrow(() -> new AccessDeniedException("El local no pertenece a su empresa."));
    }

    public Usuario getUsuarioActual() {
        UsuarioPrincipal p = getPrincipalActual();
        return usuarioRepository.findByIdAndEmpresaId(p.getUsuarioId(), p.getEmpresaId())
                .orElseThrow(() -> new AccessDeniedException("Usuario no pertenece a la empresa."));
    }

    public void validarAccesoLocal(Long localId) {
        UsuarioPrincipal p = getPrincipalActual();
        Local local = localRepository.findByIdAndEmpresaId(localId, p.getEmpresaId())
                .orElseThrow(() -> new AccessDeniedException("Acceso denegado: el local pertenece a otra empresa."));
        if (p.getRolNombre() != RolNombre.PROPIETARIO && p.getRolNombre() != RolNombre.ADMINISTRADOR) {
            if (!local.getId().equals(p.getLocalId())) {
                throw new AccessDeniedException("Solo puede operar en su local asignado.");
            }
        }
    }

    public void cambiarLocalActivo(Long localId) {
        UsuarioPrincipal p = getPrincipalActual();
        if (p.getRolNombre() != RolNombre.PROPIETARIO && p.getRolNombre() != RolNombre.ADMINISTRADOR) {
            throw new AccessDeniedException("Solo Propietario o Administrador pueden cambiar de sede.");
        }
        Local local = localRepository.findByIdAndEmpresaId(localId, p.getEmpresaId())
                .orElseThrow(() -> new AccessDeniedException("Acceso denegado: local de otra empresa."));
        p.setLocalId(local.getId());
        p.setLocalNombre(local.getNombre());
    }
}