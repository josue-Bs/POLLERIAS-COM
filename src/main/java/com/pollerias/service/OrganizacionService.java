package com.pollerias.service;

import com.pollerias.entity.Empresa;
import com.pollerias.entity.Local;
import com.pollerias.entity.Mesa;
import com.pollerias.entity.Rol;
import com.pollerias.entity.Usuario;
import com.pollerias.entity.enums.EstadoMesa;
import com.pollerias.entity.enums.RolNombre;
import com.pollerias.repository.LocalRepository;
import com.pollerias.repository.MesaRepository;
import com.pollerias.repository.RolRepository;
import com.pollerias.repository.UsuarioRepository;
import com.pollerias.security.TenantSecurityService;
import com.pollerias.security.UsuarioPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrganizacionService {


    private final SuscripcionService suscripcionService;
    private final LocalRepository localRepository;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final MesaRepository mesaRepository;
    private final PasswordEncoder passwordEncoder;
    private final TenantSecurityService tenantSecurity;
    private final AuditoriaYAlertaService auditoriaService;

    public OrganizacionService(SuscripcionService suscripcionService,
                               LocalRepository localRepository,
                               UsuarioRepository usuarioRepository,
                               RolRepository rolRepository,
                               MesaRepository mesaRepository,
                               PasswordEncoder passwordEncoder,
                               TenantSecurityService tenantSecurity,
                               AuditoriaYAlertaService auditoriaService) {
        this.suscripcionService = suscripcionService;
        this.localRepository = localRepository;
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.mesaRepository = mesaRepository;
        this.passwordEncoder = passwordEncoder;
        this.tenantSecurity = tenantSecurity;
        this.auditoriaService = auditoriaService;
    }

    public List<Local> listarLocales() {
        return localRepository.findByEmpresaIdOrderByIdAsc(
                tenantSecurity.getPrincipalActual().getEmpresaId());
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findByEmpresaIdOrderByNombreAsc(
                tenantSecurity.getPrincipalActual().getEmpresaId());
    }

    public List<Rol> listarRoles() {
        return rolRepository.findAll();
    }

    @Transactional
    public Local crearLocal(String nombre, String direccion, int cantidadMesasInicial) {
        Empresa empresa = tenantSecurity.getEmpresaActual();
        suscripcionService.validarPuedeCrearLocal(empresa.getId());

        Local local = new Local();
        local.setEmpresa(empresa);
        local.setNombre(nombre.trim());
        local.setDireccion(direccion.trim());
        local.setActivo(true);
        local = localRepository.save(local);

        for (int i = 1; i <= Math.max(1, cantidadMesasInicial); i++) {
            Mesa mesa = new Mesa();
            mesa.setEmpresa(empresa);
            mesa.setLocal(local);
            mesa.setNumero(i);
            mesa.setCapacidad(4);
            mesa.setEstado(EstadoMesa.LIBRE);
            mesaRepository.save(mesa);
        }

        auditoriaService.registrarAuditoria(
                "CREAR_LOCAL",
                "Local",
                local.getId(),
                "Nuevo local: " + local.getNombre(),
                "Expansión"
        );

        return local;
    }

    @Transactional
    public Usuario crearUsuario(String nombre,
                                String correo,
                                String contrasena,
                                RolNombre rolNombre,
                                Long localId) {

        Empresa empresa = tenantSecurity.getEmpresaActual();
        UsuarioPrincipal actor = tenantSecurity.getPrincipalActual();
        suscripcionService.validarPuedeCrearUsuario(empresa.getId());

        validarRolAsignable(actor, rolNombre);

        String correoNormalizado = normalizarCorreo(correo);

        if (usuarioRepository.existsByCorreoIgnoreCase(correoNormalizado)) {
            throw new IllegalArgumentException("El correo ya está registrado.");
        }

        if (contrasena == null || contrasena.trim().length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
        }

        Rol rol = obtenerRol(rolNombre);
        Local local = obtenerLocalEmpresa(localId, empresa.getId());

        Usuario usuario = new Usuario();
        usuario.setEmpresa(empresa);
        usuario.setLocal(local);
        usuario.setRol(rol);
        usuario.setNombre(nombre.trim());
        usuario.setCorreo(correoNormalizado);
        usuario.setContrasenaHash(passwordEncoder.encode(contrasena));
        usuario.setActivo(true);

        usuario = usuarioRepository.save(usuario);

        auditoriaService.registrarAuditoria(
                "CREAR_USUARIO",
                "Usuario",
                usuario.getId(),
                "Usuario " + usuario.getCorreo() + " con rol " + rolNombre,
                "Gestión de personal"
        );

        return usuario;
    }

    @Transactional
    public Usuario editarUsuario(Long usuarioId,
                                 String nombre,
                                 String correo,
                                 RolNombre rolNombre,
                                 Long localId,
                                 String nuevaContrasena) {

        UsuarioPrincipal actor = tenantSecurity.getPrincipalActual();
        Long empresaId = actor.getEmpresaId();

        Usuario usuario = usuarioRepository.findByIdAndEmpresaId(usuarioId, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado en esta empresa."));

        boolean esPropietario = usuario.getRol().getNombre() == RolNombre.PROPIETARIO;
        boolean esAdministrador = actor.getRolNombre() == RolNombre.ADMINISTRADOR;
        boolean esSuPropiaCuenta = usuario.getId().equals(actor.getUsuarioId());

        if (esAdministrador && esPropietario) {
            throw new AccessDeniedException("Un administrador no puede modificar la cuenta del propietario.");
        }

        if (esSuPropiaCuenta && rolNombre != actor.getRolNombre()) {
            throw new IllegalArgumentException("No puedes cambiar tu propio rol.");
        }

        validarRolAsignable(actor, rolNombre);

        String correoNormalizado = normalizarCorreo(correo);

        if (usuarioRepository.existsByCorreoIgnoreCaseAndIdNot(correoNormalizado, usuarioId)) {
            throw new IllegalArgumentException("El correo ya pertenece a otro usuario.");
        }

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }

        Rol rol = obtenerRol(rolNombre);
        Local local = obtenerLocalEmpresa(localId, empresaId);

        usuario.setNombre(nombre.trim());
        usuario.setCorreo(correoNormalizado);
        usuario.setRol(rol);
        usuario.setLocal(local);

        if (nuevaContrasena != null && !nuevaContrasena.isBlank()) {
            if (nuevaContrasena.trim().length() < 6) {
                throw new IllegalArgumentException("La nueva contraseña debe tener al menos 6 caracteres.");
            }

            usuario.setContrasenaHash(passwordEncoder.encode(nuevaContrasena.trim()));
        }

        usuarioRepository.save(usuario);

        auditoriaService.registrarAuditoria(
                "EDITAR_USUARIO",
                "Usuario",
                usuario.getId(),
                "Se actualizaron los datos de " + usuario.getCorreo(),
                "Gestión de personal"
        );

        return usuario;
    }

    @Transactional
    public void cambiarEstadoUsuario(Long usuarioId) {

        UsuarioPrincipal actor = tenantSecurity.getPrincipalActual();

        Usuario usuario = usuarioRepository.findByIdAndEmpresaId(
                        usuarioId, actor.getEmpresaId())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));

        if (usuario.getId().equals(actor.getUsuarioId())) {
            throw new IllegalArgumentException("No puedes desactivar tu propia cuenta.");
        }

        if (usuario.getRol().getNombre() == RolNombre.PROPIETARIO) {
            throw new AccessDeniedException("La cuenta del propietario no puede desactivarse desde este módulo.");
        }

        usuario.setActivo(!usuario.isActivo());
        usuarioRepository.save(usuario);

        String accion = usuario.isActivo() ? "ACTIVAR_USUARIO" : "DESACTIVAR_USUARIO";

        auditoriaService.registrarAuditoria(
                accion,
                "Usuario",
                usuario.getId(),
                "Usuario " + usuario.getCorreo()
                        + (usuario.isActivo() ? " activado." : " desactivado."),
                "Gestión de personal"
        );
    }

    @Transactional
    public Local editarLocal(Long localId, String nombre, String direccion) {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();

        Local local = localRepository.findByIdAndEmpresaId(localId, empresaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Local no encontrado en esta empresa."
                ));

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del local es obligatorio.");
        }

        if (direccion == null || direccion.trim().isEmpty()) {
            throw new IllegalArgumentException("La dirección del local es obligatoria.");
        }

        String nombreAnterior = local.getNombre();
        String direccionAnterior = local.getDireccion();

        local.setNombre(nombre.trim());
        local.setDireccion(direccion.trim());

        local = localRepository.save(local);

        auditoriaService.registrarAuditoria(
                "EDITAR_LOCAL",
                "Local",
                local.getId(),
                "Local actualizado. Nombre: " + nombreAnterior + " -> "
                        + local.getNombre() + ". Dirección: " + direccionAnterior
                        + " -> " + local.getDireccion(),
                "Gestión de locales"
        );

        return local;
    }

    @Transactional
    public Local cambiarEstadoLocal(Long localId) {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();

        Local local = localRepository.findByIdAndEmpresaId(localId, empresaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Local no encontrado en esta empresa."
                ));

        boolean nuevoEstado = !local.isActivo();
        local.setActivo(nuevoEstado);

        local = localRepository.save(local);

        auditoriaService.registrarAuditoria(
                nuevoEstado ? "ACTIVAR_LOCAL" : "DESACTIVAR_LOCAL",
                "Local",
                local.getId(),
                "Se " + (nuevoEstado ? "activó" : "desactivó")
                        + " el local " + local.getNombre(),
                "Gestión de locales"
        );

        return local;
    }
    private Rol obtenerRol(RolNombre rolNombre) {
        return rolRepository.findByNombre(rolNombre)
                .orElseThrow(() -> new IllegalArgumentException("Rol no válido."));
    }

    private Local obtenerLocalEmpresa(Long localId, Long empresaId) {
        if (localId == null) {
            return null;
        }

        return localRepository.findByIdAndEmpresaId(localId, empresaId)
                .filter(Local::isActivo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El local no existe, está inactivo o no pertenece a esta empresa."
                ));
    }

    private String normalizarCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("El correo es obligatorio.");
        }

        return correo.trim().toLowerCase();
    }

    private void validarRolAsignable(UsuarioPrincipal actor, RolNombre rolSolicitado) {
        if (rolSolicitado == null) {
            throw new IllegalArgumentException("Debes seleccionar un rol.");
        }

        if (actor.getRolNombre() == RolNombre.ADMINISTRADOR
                && rolSolicitado == RolNombre.PROPIETARIO) {
            throw new AccessDeniedException("Un administrador no puede asignar el rol de propietario.");
        }
    }
}
