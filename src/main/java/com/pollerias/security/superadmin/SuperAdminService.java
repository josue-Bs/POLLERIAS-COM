package com.pollerias.security.superadmin;

import com.pollerias.entity.SuperAdmin;
import com.pollerias.repository.SuperAdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class SuperAdminService {

    private final SuperAdminRepository superAdminRepository;
    private final PasswordEncoder passwordEncoder;

    public SuperAdminService(
            SuperAdminRepository superAdminRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.superAdminRepository = superAdminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public SuperAdmin crearPrimerSuperAdmin(
            String nombre,
            String correo,
            String contrasena
    ) {
        if (superAdminRepository.count() > 0) {
            throw new IllegalStateException(
                    "Ya existe un SUPERADMIN registrado."
            );
        }

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio."
            );
        }

        nombre = nombre.trim();

        if (nombre.length() > 120) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 120 caracteres."
            );
        }

        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException(
                    "El correo es obligatorio."
            );
        }

        correo = correo.trim().toLowerCase(Locale.ROOT);

        if (correo.length() > 150
                || !correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException(
                    "El correo electrónico no es válido."
            );
        }

        if (superAdminRepository.existsByCorreoIgnoreCase(correo)) {
            throw new IllegalArgumentException(
                    "Ya existe una cuenta con ese correo."
            );
        }

        if (contrasena == null || contrasena.length() < 12) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 12 caracteres."
            );
        }

        int bytes = contrasena.getBytes(StandardCharsets.UTF_8).length;

        if (bytes > 72) {
            throw new IllegalArgumentException(
                    "La contraseña supera el límite permitido por BCrypt."
            );
        }

        SuperAdmin superAdmin = new SuperAdmin();
        superAdmin.setNombre(nombre);
        superAdmin.setCorreo(correo);
        superAdmin.setContrasenaHash(
                passwordEncoder.encode(contrasena)
        );
        superAdmin.setActivo(true);

        return superAdminRepository.save(superAdmin);
    }
}