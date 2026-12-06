
package com.pollerias.security;

import com.pollerias.entity.enums.RolNombre;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class UsuarioPrincipal implements UserDetails {
    private final Long usuarioId;
    private final Long empresaId;
    private final String empresaNombre;
    private Long localId;
    private String localNombre;
    private final RolNombre rolNombre;
    private final String nombreCompleto;
    private final String correo;
    private final String passwordHash;
    private final boolean activo;

    public UsuarioPrincipal(Long usuarioId, Long empresaId, String empresaNombre,
                            Long localId, String localNombre, RolNombre rolNombre,
                            String nombreCompleto, String correo, String passwordHash, boolean activo) {
        this.usuarioId = usuarioId;
        this.empresaId = empresaId;
        this.empresaNombre = empresaNombre;
        this.localId = localId;
        this.localNombre = localNombre;
        this.rolNombre = rolNombre;
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
        this.passwordHash = passwordHash;
        this.activo = activo;
    }

    public Long getUsuarioId() { return usuarioId; }
    public Long getEmpresaId() { return empresaId; }
    public String getEmpresaNombre() { return empresaNombre; }
    public Long getLocalId() { return localId; }
    public void setLocalId(Long localId) { this.localId = localId; }
    public String getLocalNombre() { return localNombre; }
    public void setLocalNombre(String localNombre) { this.localNombre = localNombre; }
    public RolNombre getRolNombre() { return rolNombre; }
    public String getNombreCompleto() { return nombreCompleto; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rolNombre.name()));
    }

    @Override public String getPassword() { return passwordHash; }
    @Override public String getUsername() { return correo; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return activo; }
}