package com.pollerias.controller;

import com.pollerias.entity.enums.RolNombre;
import com.pollerias.service.AuditoriaYAlertaService;
import com.pollerias.service.CatalogoYRecetaService;
import com.pollerias.service.OrganizacionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final OrganizacionService organizacionService;
    private final CatalogoYRecetaService catalogoService;
    private final AuditoriaYAlertaService auditoriaService;

    public AdminController(OrganizacionService organizacionService,
                           CatalogoYRecetaService catalogoService,
                           AuditoriaYAlertaService auditoriaService) {
        this.organizacionService = organizacionService;
        this.catalogoService = catalogoService;
        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("locales", organizacionService.listarLocales());
        model.addAttribute("usuarios", organizacionService.listarUsuarios());
        model.addAttribute("roles", RolNombre.values());
        model.addAttribute("categorias", catalogoService.listarCategorias());
        model.addAttribute("productos", catalogoService.listarProductos());
        model.addAttribute("auditorias", auditoriaService.listarAuditorias());
        return "admin/index";
    }

    @PostMapping("/locales")
    public String crearLocal(@RequestParam String nombre,
                             @RequestParam String direccion,
                             @RequestParam(defaultValue = "8") int mesas,
                             RedirectAttributes ra) {
        organizacionService.crearLocal(nombre, direccion, mesas);
        ra.addFlashAttribute("exito", "Local creado con sus mesas iniciales.");
        return "redirect:/admin";
    }

    @PostMapping("/locales/editar")
    public String editarLocal(@RequestParam Long localId,
                              @RequestParam String nombre,
                              @RequestParam String direccion,
                              RedirectAttributes ra) {

        organizacionService.editarLocal(localId, nombre, direccion);
        ra.addFlashAttribute("exito", "Local actualizado correctamente.");
        return "redirect:/admin";
    }

    @PostMapping("/locales/estado")
    public String cambiarEstadoLocal(@RequestParam Long localId,
                                     RedirectAttributes ra) {

        organizacionService.cambiarEstadoLocal(localId);
        ra.addFlashAttribute("exito", "Estado del local actualizado.");
        return "redirect:/admin";
    }
    @PostMapping("/usuarios")
    public String crearUsuario(@RequestParam String nombre,
                               @RequestParam String correo,
                               @RequestParam String contrasena,
                               @RequestParam RolNombre rol,
                               @RequestParam(required = false) Long localId,
                               RedirectAttributes ra) {
        organizacionService.crearUsuario(nombre, correo, contrasena, rol, localId);
        ra.addFlashAttribute("exito", "Usuario creado correctamente.");
        return "redirect:/admin";
    }

    @PostMapping("/usuarios/editar")
    public String editarUsuario(@RequestParam Long usuarioId,
                                @RequestParam String nombre,
                                @RequestParam String correo,
                                @RequestParam RolNombre rol,
                                @RequestParam(required = false) Long localId,
                                @RequestParam(required = false) String nuevaContrasena,
                                RedirectAttributes ra) {

        organizacionService.editarUsuario(
                usuarioId, nombre, correo, rol, localId, nuevaContrasena
        );

        ra.addFlashAttribute("exito", "Usuario actualizado correctamente.");
        return "redirect:/admin";
    }

    @PostMapping("/usuarios/estado")
    public String cambiarEstadoUsuario(@RequestParam Long usuarioId,
                                       RedirectAttributes ra) {

        organizacionService.cambiarEstadoUsuario(usuarioId);
        ra.addFlashAttribute("exito", "Estado del usuario actualizado.");
        return "redirect:/admin";
    }

    @PostMapping("/categorias")
    public String crearCategoria(@RequestParam String nombre, RedirectAttributes ra) {
        catalogoService.crearCategoria(nombre);
        ra.addFlashAttribute("exito", "Categoría creada.");
        return "redirect:/admin";
    }

    @PostMapping("/productos")
    public String crearProducto(@RequestParam Long categoriaId,
                                @RequestParam String nombre,
                                @RequestParam BigDecimal precio,
                                RedirectAttributes ra) {
        catalogoService.crearProducto(categoriaId, nombre, precio);
        ra.addFlashAttribute("exito", "Producto registrado en catálogo.");
        return "redirect:/admin";
    }

    @PostMapping("/productos/precio")
    public String cambiarPrecio(@RequestParam Long productoId,
                                @RequestParam BigDecimal nuevoPrecio,
                                @RequestParam(required = false) String motivo,
                                RedirectAttributes ra) {
        catalogoService.actualizarPrecio(productoId, nuevoPrecio, motivo);
        ra.addFlashAttribute("exito", "Precio actualizado y registrado en auditoría.");
        return "redirect:/admin";
    }

    @PostMapping("/productos/disponibilidad")
    public String toggleDisponibilidad(@RequestParam Long productoId) {
        catalogoService.toggleDisponibilidad(productoId);
        return "redirect:/admin";
    }
}
