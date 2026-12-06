
package com.pollerias.config;

import com.pollerias.entity.Local;
import com.pollerias.entity.enums.RolNombre;
import com.pollerias.repository.AlertaRepository;
import com.pollerias.repository.LocalRepository;
import com.pollerias.security.UsuarioPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Collections;
import java.util.List;

@ControllerAdvice
public class GlobalModelAttributes {

    private final LocalRepository localRepository;
    private final AlertaRepository alertaRepository;

    public GlobalModelAttributes(LocalRepository localRepository, AlertaRepository alertaRepository) {
        this.localRepository = localRepository;
        this.alertaRepository = alertaRepository;
    }

    @ModelAttribute("principal")
    public UsuarioPrincipal principal(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof UsuarioPrincipal up) {
            return up;
        }
        return null;
    }

    @ModelAttribute("localesEmpresa")
    public List<Local> localesEmpresa(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof UsuarioPrincipal up) {
            if (up.getRolNombre() == RolNombre.PROPIETARIO || up.getRolNombre() == RolNombre.ADMINISTRADOR) {
                return localRepository.findByEmpresaIdAndActivoTrueOrderByIdAsc(up.getEmpresaId());
            }
        }
        return Collections.emptyList();
    }

    @ModelAttribute("alertasPendientesCount")
    public long alertasPendientesCount(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof UsuarioPrincipal up) {
            return alertaRepository.countByEmpresaIdAndEstado(up.getEmpresaId(), "PENDIENTE");
        }
        return 0L;
    }
}