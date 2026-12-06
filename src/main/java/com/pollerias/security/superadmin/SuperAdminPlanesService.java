package com.pollerias.security.superadmin;

import com.pollerias.entity.Plan;
import com.pollerias.repository.PlanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class SuperAdminPlanesService {

    private final PlanRepository planRepository;

    public SuperAdminPlanesService(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @Transactional(readOnly = true)
    public List<Plan> listarPlanes() {
        return planRepository.findAllByOrderByPrecioMensualAsc();
    }

    @Transactional(readOnly = true)
    public Plan obtenerPlan(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El plan solicitado no existe."
                ));
    }

    public void guardarPlan(Plan datos) {

        validar(datos);

        String nombre = datos.getNombre().trim();

        planRepository.findByNombreIgnoreCase(nombre)
                .ifPresent(existente -> {
                    if (!existente.getId().equals(datos.getId())) {
                        throw new IllegalArgumentException(
                                "Ya existe un plan con ese nombre."
                        );
                    }
                });

        Plan plan;

        if (datos.getId() == null) {
            plan = new Plan();
        } else {
            plan = obtenerPlan(datos.getId());
        }

        plan.setNombre(nombre);
        plan.setDescripcion(datos.getDescripcion());
        plan.setPrecioMensual(datos.getPrecioMensual());
        plan.setLimiteLocales(datos.getLimiteLocales());
        plan.setLimiteUsuarios(datos.getLimiteUsuarios());
        plan.setInventarioCompleto(datos.isInventarioCompleto());
        plan.setReportesAvanzados(datos.isReportesAvanzados());
        plan.setNivelSoporte(datos.getNivelSoporte().trim());

        if (datos.getId() == null) {
            plan.setActivo(true);
        }

        planRepository.save(plan);
    }

    public void cambiarEstado(Long id) {
        Plan plan = obtenerPlan(id);
        plan.setActivo(!plan.isActivo());
        planRepository.save(plan);
    }

    private void validar(Plan plan) {

        if (plan.getNombre() == null || plan.getNombre().isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del plan es obligatorio."
            );
        }

        if (plan.getNombre().trim().length() > 50) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 50 caracteres."
            );
        }

        if (plan.getPrecioMensual() == null
                || plan.getPrecioMensual().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "El precio mensual debe ser mayor que cero."
            );
        }

        if (plan.getPrecioMensual().scale() > 2) {
            throw new IllegalArgumentException(
                    "El precio solo puede tener dos decimales."
            );
        }

        if (plan.getPrecioMensual().compareTo(
                new BigDecimal("99999999.99")) > 0) {
            throw new IllegalArgumentException(
                    "El precio supera el máximo permitido."
            );
        }

        if (plan.getLimiteLocales() != null
                && plan.getLimiteLocales() < 1) {
            throw new IllegalArgumentException(
                    "El límite de locales debe ser mayor que cero o ilimitado."
            );
        }

        if (plan.getLimiteUsuarios() != null
                && plan.getLimiteUsuarios() < 1) {
            throw new IllegalArgumentException(
                    "El límite de usuarios debe ser mayor que cero o ilimitado."
            );
        }

        if (plan.getNivelSoporte() == null
                || plan.getNivelSoporte().isBlank()) {
            throw new IllegalArgumentException(
                    "Debes indicar el nivel de soporte."
            );
        }

        if (plan.getNivelSoporte().trim().length() > 50) {
            throw new IllegalArgumentException(
                    "El nivel de soporte no puede superar los 50 caracteres."
            );
        }
    }
}