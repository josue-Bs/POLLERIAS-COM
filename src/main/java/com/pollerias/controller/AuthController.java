
package com.pollerias.controller;

import com.pollerias.entity.enums.RolNombre;
import com.pollerias.security.TenantSecurityService;
import com.pollerias.security.UsuarioPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final TenantSecurityService tenantSecurity;

    public AuthController(TenantSecurityService tenantSecurity) {
        this.tenantSecurity = tenantSecurity;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/")
    public String inicio() {
        UsuarioPrincipal p = tenantSecurity.getPrincipalActual();
        if (p.getRolNombre() == RolNombre.PROPIETARIO || p.getRolNombre() == RolNombre.ADMINISTRADOR) {
            return "redirect:/dashboard";
        }
        if (p.getRolNombre() == RolNombre.COCINA) {
            return "redirect:/cocina";
        }
        if (p.getRolNombre() == RolNombre.ALMACEN) {
            return "redirect:/inventario";
        }
        return "redirect:/pos";
    }

    @PostMapping("/cambiar-local")
    public String cambiarLocal(@RequestParam Long localId, RedirectAttributes ra) {
        tenantSecurity.cambiarLocalActivo(localId);
        ra.addFlashAttribute("exito", "Sede activa actualizada correctamente.");
        return "redirect:/";
    }
}