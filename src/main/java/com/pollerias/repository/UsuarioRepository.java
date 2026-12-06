package com.pollerias.repository;

import com.pollerias.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    @Query("SELECT u FROM Usuario u JOIN FETCH u.empresa JOIN FETCH u.rol LEFT JOIN FETCH u.local WHERE u.correo = :correo")
    Optional<Usuario> findByCorreoWithContext(String correo);

    @Query("SELECT u FROM Usuario u JOIN FETCH u.empresa JOIN FETCH u.rol LEFT JOIN FETCH u.local WHERE u.empresa.id = :empresaId ORDER BY u.nombre ASC")
    List<Usuario> findByEmpresaIdOrderByNombreAsc(@Param("empresaId") Long empresaId);

    Optional<Usuario> findByIdAndEmpresaId(Long id, Long empresaId);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Long id);

    long countByEmpresaId(Long empresaId);

    @Query("""
        SELECT u FROM Usuario u
        JOIN FETCH u.empresa
        JOIN FETCH u.rol
        LEFT JOIN FETCH u.local
        WHERE (
            :busqueda IS NULL
            OR LOWER(u.nombre) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR LOWER(u.correo) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR LOWER(u.empresa.razonSocial) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR u.empresa.ruc LIKE CONCAT('%', :busqueda, '%')
        )
        ORDER BY u.id DESC
    """)
    List<Usuario> buscarGlobalmente(@Param("busqueda") String busqueda);
}
