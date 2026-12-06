package com.pollerias.repository;

import com.pollerias.entity.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

    Optional<Empresa> findByRuc(String ruc);

    List<Empresa> findByRazonSocialContainingIgnoreCaseOrRucContainingIgnoreCaseOrderByIdDesc(
            String razonSocial,
            String ruc
    );
}
