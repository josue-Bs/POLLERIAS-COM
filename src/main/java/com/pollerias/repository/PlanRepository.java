package com.pollerias.repository;

import com.pollerias.entity.Plan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlanRepository extends JpaRepository<Plan, Long> {

    Optional<Plan> findByNombreIgnoreCase(String nombre);

    List<Plan> findAllByOrderByPrecioMensualAsc();

    List<Plan> findByActivoTrueOrderByPrecioMensualAsc();

    boolean existsByNombreIgnoreCase(String nombre);
}