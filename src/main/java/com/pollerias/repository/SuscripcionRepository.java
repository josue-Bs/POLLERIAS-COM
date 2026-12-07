
package com.pollerias.repository;

import com.pollerias.entity.Suscripcion;
import com.pollerias.entity.enums.EstadoSuscripcion;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SuscripcionRepository extends JpaRepository<Suscripcion, Long> {

    @EntityGraph(attributePaths = {"empresa", "plan"})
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
}