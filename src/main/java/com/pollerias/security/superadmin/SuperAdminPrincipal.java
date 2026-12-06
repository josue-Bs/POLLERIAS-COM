package com.pollerias.security.superadmin;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class SuperAdminPrincipal implements UserDetails {

    private final Long superAdminId;
    private final String nombre;
    private final String correo;
    private final String passwordHash;
    private final boolean activo;

    public SuperAdminPrincipal(
            Long superAdminId,
            String nombre,
            String correo,
            String passwordHash,
            boolean activo
    ) {
        this.superAdminId = superAdminId;
        this.nombre = nombre;
        this.correo = correo;
        this.passwordHash = passwordHash;
        this.activo = activo;
    }

    public Long getSuperAdminId() {
        return superAdminId;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN"));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return correo;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }
}