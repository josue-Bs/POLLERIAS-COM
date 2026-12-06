package com.pollerias.security.superadmin;

import com.pollerias.repository.SuperAdminRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class SuperAdminBootstrap implements ApplicationRunner {

    private static final Logger log =
            LoggerFactory.getLogger(SuperAdminBootstrap.class);

    private final SuperAdminRepository superAdminRepository;
    private final SuperAdminService superAdminService;

    public SuperAdminBootstrap(
            SuperAdminRepository superAdminRepository,
            SuperAdminService superAdminService
    ) {
        this.superAdminRepository = superAdminRepository;
        this.superAdminService = superAdminService;
    }

    @Override
    public void run(ApplicationArguments args) {

        if (superAdminRepository.count() > 0) {
            log.info("Ya existe un SUPERADMIN. No se ejecutará el registro inicial.");
            return;
        }

        String nombre = System.getenv("SUPERADMIN_NOMBRE");
        String correo = System.getenv("SUPERADMIN_CORREO");
        String contrasena = System.getenv("SUPERADMIN_CONTRASENA");

        boolean nombreConfigurado = nombre != null && !nombre.isBlank();
        boolean correoConfigurado = correo != null && !correo.isBlank();
        boolean contrasenaConfigurada =
                contrasena != null && !contrasena.isBlank();

        if (!nombreConfigurado && !correoConfigurado
                && !contrasenaConfigurada) {
            log.info("No se configuraron credenciales iniciales de SUPERADMIN.");
            return;
        }

        if (!nombreConfigurado || !correoConfigurado
                || !contrasenaConfigurada) {
            throw new IllegalStateException(
                    "Configuración incompleta del SUPERADMIN. "
                    + "Verifica las variables de entorno."
            );
        }

        superAdminService.crearPrimerSuperAdmin(
                nombre,
                correo,
                contrasena
        );

        log.info("Cuenta inicial SUPERADMIN creada correctamente.");
    }
}