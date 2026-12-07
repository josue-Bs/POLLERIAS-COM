package com.pollerias.repository;

import com.pollerias.entity.PagoSuscripcion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PagoSuscripcionRepository
        extends JpaRepository<PagoSuscripcion, Long> {

    @EntityGraph(attributePaths = {
            "empresa",
            "suscripcion",
            "suscripcion.plan"
    })
    List<PagoSuscripcion> findAllByOrderByFechaHoraDesc();
}