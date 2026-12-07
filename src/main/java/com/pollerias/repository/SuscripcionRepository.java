package com.pollerias.repository;

import com.pollerias.entity.Suscripcion;
import com.pollerias.entity.enums.EstadoSuscripcion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SuscripcionRepository extends JpaRepository<Suscripcion, Long> {

    List<Suscripcion> findAllByOrderByFechaCreacionDesc();

    List<Suscripcion> findByEmpresaIdOrderByFechaInicioDesc(Long empresaId);

    List<Suscripcion> findByEstadoAndFechaFinBefore(
            EstadoSuscripcion estado,
            LocalDate fecha
    );

    List<Suscripcion> findByEmpresaIdAndEstadoIn(
            Long empresaId,
            List<EstadoSuscripcion> estados
    );

    Optional<Suscripcion>
    findFirstByEmpresaIdAndEstadoAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqualOrderByFechaFinDesc(
            Long empresaId,
            EstadoSuscripcion estado,
            LocalDate fechaInicio,
            LocalDate fechaFin
    );

    // Empresas con suscripción activa y vigente.

    @Query("""
        SELECT COUNT(DISTINCT s.empresa.id)
        FROM Suscripcion s
        WHERE s.estado = :estado
        AND s.empresa.activa = true
        AND s.fechaInicio <= :hoy
        AND s.fechaFin >= :hoy
    """)
    long contarEmpresasConSuscripcionActiva(
            @Param("estado") EstadoSuscripcion estado,
            @Param("hoy") LocalDate hoy
    );

    // Suscripciones vencidas.

    long countByEstado(EstadoSuscripcion estado);

    // Próximos vencimientos.

    @EntityGraph(attributePaths = {"empresa", "plan"})
    @Query("""
        SELECT s
        FROM Suscripcion s
        WHERE s.estado = :estado
        AND s.fechaFin >= :hoy
        AND s.fechaFin <= :limite
        AND s.empresa.activa = true
        ORDER BY s.fechaFin ASC
    """)
    List<Suscripcion> buscarProximosVencimientos(
            @Param("estado") EstadoSuscripcion estado,
            @Param("hoy") LocalDate hoy,
            @Param("limite") LocalDate limite
    );
}