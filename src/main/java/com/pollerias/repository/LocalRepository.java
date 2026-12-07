package com.pollerias.repository;

import com.pollerias.entity.Local;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LocalRepository extends JpaRepository<Local, Long> {

    List<Local> findByEmpresaIdAndActivoTrueOrderByIdAsc(Long empresaId);

    List<Local> findByEmpresaIdOrderByIdAsc(Long empresaId);

    Optional<Local> findByIdAndEmpresaId(Long id, Long empresaId);

    long countByEmpresaId(Long empresaId);

    long countByEmpresaIdAndActivoTrue(Long empresaId);

    @Query("""
        SELECT l FROM Local l
        JOIN FETCH l.empresa
        WHERE (
            :busqueda IS NULL
            OR LOWER(l.nombre) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR LOWER(l.direccion) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR LOWER(l.empresa.razonSocial) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR l.empresa.ruc LIKE CONCAT('%', :busqueda, '%')
        )
        ORDER BY l.id DESC
    """)
    List<Local> buscarGlobalmente(@Param("busqueda") String busqueda);
}
