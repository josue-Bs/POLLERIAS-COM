
package com.pollerias.security;

import com.pollerias.entity.Local;
import com.pollerias.entity.Usuario;
import com.pollerias.repository.LocalRepository;
import com.pollerias.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final LocalRepository localRepository;

    public CustomUserDetailsService(UsuarioRepository usuarioRepository, LocalRepository localRepository) {
        this.usuarioRepository = usuarioRepository;
        this.localRepository = localRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario u = usuarioRepository.findByCorreoWithContext(correo)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + correo));

        if (!u.getEmpresa().isActiva()) {
            throw new UsernameNotFoundException("Empresa inactiva");
        }

        Local localActivo = u.getLocal();
        if (localActivo == null) {
            List<Local> locales = localRepository.findByEmpresaIdAndActivoTrueOrderByIdAsc(u.getEmpresa().getId());
            if (!locales.isEmpty()) {
                localActivo = locales.get(0);
            }
        }

        Long localId = localActivo != null ? localActivo.getId() : null;
        String localNombre = localActivo != null ? localActivo.getNombre() : "Sin local";

        return new UsuarioPrincipal(
                u.getId(),
                u.getEmpresa().getId(),
                u.getEmpresa().getRazonSocial(),
                localId,
                localNombre,
                u.getRol().getNombre(),
                u.getNombre(),
                u.getCorreo(),
                u.getContrasenaHash(),
                u.isActivo()
        );
    }
}