package com.pollerias.service;

import com.pollerias.entity.enums.RolNombre;
import com.pollerias.repository.EmpresaRepository;
import com.pollerias.repository.LocalRepository;
import com.pollerias.repository.UsuarioRepository;
import com.pollerias.security.TenantSecurityService;
import com.pollerias.security.UsuarioPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TenantSecurityServiceTest {

    @Mock private EmpresaRepository empresaRepository;
    @Mock private LocalRepository localRepository;
    @Mock private UsuarioRepository usuarioRepository;

    @InjectMocks
    private TenantSecurityService tenantSecurityService;

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void debeRechazarAccesoALocalDeOtraEmpresa() {
        UsuarioPrincipal principal = new UsuarioPrincipal(
                1L, 10L, "Empresa A", 100L, "Local A",
                RolNombre.PROPIETARIO, "Dueño A", "a@a.pe", "hash", true);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));

        when(localRepository.findByIdAndEmpresaId(999L, 10L)).thenReturn(Optional.empty());

        assertThrows(AccessDeniedException.class, () -> tenantSecurityService.cambiarLocalActivo(999L));
    }

    @Test
    void mozoNoPuedeCambiarDeLocal() {
        UsuarioPrincipal principal = new UsuarioPrincipal(
                2L, 10L, "Empresa A", 100L, "Local A",
                RolNombre.MOZO, "Mozo A", "m@a.pe", "hash", true);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));

        assertThrows(AccessDeniedException.class, () -> tenantSecurityService.cambiarLocalActivo(101L));
    }
}