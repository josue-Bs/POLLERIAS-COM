package com.pollerias.repository;

import com.pollerias.entity.PagoSuscripcion;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface PagoSuscripcionRepository
        extends JpaRepository<PagoSuscripcion, Long> {

    @EntityGraph(attributePaths = {"empresa", "suscripcion", "suscripcion.plan"})
List<PagoSuscripcion> findAllByOrderByFechaHoraDesc();

    @Query("""
        SELECT COALESCE(SUM(p.monto), 0)
        FROM PagoSuscripcion p
        WHERE p.fechaHora >= :inicio
        AND p.fechaHora < :fin
    """)
    BigDecimal calcularIngresosEntreFechas(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );

    @EntityGraph(attributePaths = {
            "empresa",
            "suscripcion",
            "suscripcion.plan"
    })
    List<PagoSuscripcion> findTop10ByOrderByFechaHoraDesc();

    long count();
}