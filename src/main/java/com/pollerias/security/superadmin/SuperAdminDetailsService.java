package com.pollerias.security.superadmin;

import com.pollerias.entity.SuperAdmin;
import com.pollerias.repository.SuperAdminRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public class SuperAdminDetailsService implements UserDetailsService {

    private final SuperAdminRepository superAdminRepository;

    public SuperAdminDetailsService(SuperAdminRepository superAdminRepository) {
        this.superAdminRepository = superAdminRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String correo)
            throws UsernameNotFoundException {

        SuperAdmin superAdmin = superAdminRepository
                .findByCorreoIgnoreCase(correo.trim())
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Superadministrador no encontrado."
                        )
                );

        return new SuperAdminPrincipal(
                superAdmin.getId(),
                superAdmin.getNombre(),
                superAdmin.getCorreo(),
                superAdmin.getContrasenaHash(),
                superAdmin.isActivo()
        );
    }
}