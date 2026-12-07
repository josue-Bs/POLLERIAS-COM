package com.pollerias.security;

import com.pollerias.service.SuscripcionService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class SuscripcionSecurityFilter extends OncePerRequestFilter {

    private final SuscripcionService suscripcionService;

    public SuscripcionSecurityFilter(
            SuscripcionService suscripcionService) {
        this.suscripcionService = suscripcionService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getServletPath();

        return path.equals("/login")
                || path.equals("/logout")
                || path.equals("/suscripcion-vencida")
                || path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.startsWith("/images/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal()
                instanceof UsuarioPrincipal principal)) {

            filterChain.doFilter(request, response);
            return;
        }

        try {

            suscripcionService.obtenerSuscripcionActiva(
                    principal.getEmpresaId()
            );

            filterChain.doFilter(request, response);

        } catch (IllegalStateException e) {

            response.sendRedirect(
                    request.getContextPath()
                            + "/suscripcion-vencida"
            );
        }
    }
}