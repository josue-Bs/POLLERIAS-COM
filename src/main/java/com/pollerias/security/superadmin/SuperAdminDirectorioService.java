package com.pollerias.security.superadmin;

import com.pollerias.entity.Usuario;
import com.pollerias.entity.Local;
import com.pollerias.repository.UsuarioRepository;
import com.pollerias.repository.LocalRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SuperAdminDirectorioService {

    private final UsuarioRepository usuarioRepository;
    private final LocalRepository localRepository;

    public SuperAdminDirectorioService(
            UsuarioRepository usuarioRepository,
            LocalRepository localRepository
    ) {
        this.usuarioRepository = usuarioRepository;
        this.localRepository = localRepository;
    }

    public List<Usuario> buscarUsuarios(String busqueda) {

        String termino = normalizar(busqueda);

        return usuarioRepository.buscarGlobalmente(termino);
    }

    public List<Local> buscarLocales(String busqueda) {

        String termino = normalizar(busqueda);

        return localRepository.buscarGlobalmente(termino);
    }

    private String normalizar(String busqueda) {

        if (busqueda == null || busqueda.isBlank()) {
            return null;
        }

        return busqueda.trim();
    }
}
