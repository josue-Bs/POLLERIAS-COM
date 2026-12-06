package com.pollerias.security.superadmin;

import com.pollerias.entity.Empresa;
import com.pollerias.repository.EmpresaRepository;
import com.pollerias.repository.UsuarioRepository;
import com.pollerias.repository.LocalRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SuperAdminEmpresasService {

    private final EmpresaRepository empresaRepository;
    private final UsuarioRepository usuarioRepository;
    private final LocalRepository localRepository;

    public SuperAdminEmpresasService(
            EmpresaRepository empresaRepository,
            UsuarioRepository usuarioRepository,
            LocalRepository localRepository
    ) {
        this.empresaRepository = empresaRepository;
        this.usuarioRepository = usuarioRepository;
        this.localRepository = localRepository;
    }

    public List<Empresa> listarEmpresas(String busqueda) {

        if (busqueda == null || busqueda.isBlank()) {
            return empresaRepository.findAll(
                    org.springframework.data.domain.Sort.by(
                            org.springframework.data.domain.Sort.Direction.DESC,
                            "id"
                    )
            );
        }

        String termino = busqueda.trim();

        return empresaRepository
                .findByRazonSocialContainingIgnoreCaseOrRucContainingIgnoreCaseOrderByIdDesc(
                        termino,
                        termino
                );
    }

    public Empresa obtenerEmpresa(Long id) {
        return empresaRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("La empresa no existe.")
                );
    }

    public long contarUsuarios(Long empresaId) {
        return usuarioRepository.countByEmpresaId(empresaId);
    }

    public long contarLocales(Long empresaId) {
        return localRepository.countByEmpresaId(empresaId);
    }
}
