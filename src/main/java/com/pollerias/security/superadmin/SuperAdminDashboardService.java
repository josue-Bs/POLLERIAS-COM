package com.pollerias.security.superadmin;

import com.pollerias.repository.EmpresaRepository;
import com.pollerias.repository.LocalRepository;
import com.pollerias.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

@Service
public class SuperAdminDashboardService {

    private final EmpresaRepository empresaRepository;
    private final UsuarioRepository usuarioRepository;
    private final LocalRepository localRepository;

    public SuperAdminDashboardService(
            EmpresaRepository empresaRepository,
            UsuarioRepository usuarioRepository,
            LocalRepository localRepository
    ) {
        this.empresaRepository = empresaRepository;
        this.usuarioRepository = usuarioRepository;
        this.localRepository = localRepository;
    }

    public long obtenerTotalEmpresas() {
        return empresaRepository.count();
    }

    public long obtenerTotalUsuarios() {
        return usuarioRepository.count();
    }

    public long obtenerTotalLocales() {
        return localRepository.count();
    }
}
