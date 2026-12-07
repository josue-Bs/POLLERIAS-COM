package com.pollerias.service;

import com.pollerias.entity.Empresa;
import com.pollerias.entity.Plan;
import com.pollerias.entity.Suscripcion;
import com.pollerias.entity.enums.EstadoSuscripcion;
import com.pollerias.repository.EmpresaRepository;
import com.pollerias.repository.PlanRepository;
import com.pollerias.repository.SuscripcionRepository;
import com.pollerias.repository.LocalRepository;
import com.pollerias.repository.UsuarioRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class SuscripcionService {

    private final SuscripcionRepository suscripcionRepository;
    private final EmpresaRepository empresaRepository;
    private final PlanRepository planRepository;
    private final LocalRepository localRepository;
    private final UsuarioRepository usuarioRepository;

    public SuscripcionService(
            SuscripcionRepository suscripcionRepository,
            EmpresaRepository empresaRepository,
            PlanRepository planRepository,
            LocalRepository localRepository,
            UsuarioRepository usuarioRepository) {

        this.suscripcionRepository = suscripcionRepository;
        this.empresaRepository = empresaRepository;
        this.planRepository = planRepository;
        this.localRepository = localRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // LISTAR SUSCRIPCIONES

    public List<Suscripcion> listarSuscripciones() {
        actualizarVencimientos();

        return suscripcionRepository.findAllByOrderByFechaCreacionDesc();
    }

    // LISTAR EMPRESAS

    @Transactional(readOnly = true)
    public List<Empresa> listarEmpresas() {
        return empresaRepository.findAll(
                Sort.by(Sort.Direction.ASC, "razonSocial")
        );
    }

    // LISTAR PLANES ACTIVOS

    @Transactional(readOnly = true)
    public List<Plan> listarPlanes() {
        return planRepository.findByActivoTrueOrderByPrecioMensualAsc();
    }

    // CREAR SUSCRIPCION

    public Suscripcion crearSuscripcion(
            Long empresaId,
            Long planId,
            LocalDate fechaInicio,
            LocalDate fechaFin) {

        if (fechaInicio == null || fechaFin == null) {
            throw new IllegalArgumentException(
                    "Debes indicar las fechas de la suscripción."
            );
        }

        if (fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException(
                    "La fecha de vencimiento no puede ser anterior al inicio."
            );
        }

        if (fechaFin.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "No puedes crear una suscripción con fecha de vencimiento pasada."
            );
        }

        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La empresa no existe."
                ));

        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El plan no existe."
                ));

        if (!plan.isActivo()) {
            throw new IllegalArgumentException(
                    "No puedes asignar un plan desactivado."
            );
        }

        actualizarVencimientos();
  
        List<Suscripcion> anteriores =
                suscripcionRepository.findByEmpresaIdAndEstadoIn(
                        empresaId,
                        List.of(
                                EstadoSuscripcion.ACTIVA,
                                EstadoSuscripcion.PENDIENTE
                        )
                );

        boolean tieneVigente = anteriores.stream().anyMatch(s ->
                !s.getFechaFin().isBefore(fechaInicio)
                        && !s.getFechaInicio().isAfter(fechaFin)
        );

        if (tieneVigente) {
            throw new IllegalArgumentException(
                    "La empresa ya tiene una suscripción vigente o programada para esas fechas."
            );
        }

        Suscripcion suscripcion = new Suscripcion();

        suscripcion.setEmpresa(empresa);
        suscripcion.setPlan(plan);

        suscripcion.setFechaInicio(fechaInicio);
        suscripcion.setFechaFin(fechaFin);

        suscripcion.setPrecioContratado(plan.getPrecioMensual());

        suscripcion.setLimiteLocalesContratado(
                plan.getLimiteLocales()
        );

        suscripcion.setLimiteUsuariosContratado(
                plan.getLimiteUsuarios()
        );

        suscripcion.setEstado(
                fechaInicio.isAfter(LocalDate.now())
                        ? EstadoSuscripcion.PENDIENTE
                        : EstadoSuscripcion.ACTIVA
        );

        return suscripcionRepository.save(suscripcion);
    }

    // OBTENER SUSCRIPCION

    @Transactional(readOnly = true)
    public Suscripcion obtenerSuscripcion(Long id) {
        return suscripcionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La suscripción no existe."
                ));
    }

    // RENOVAR SUSCRIPCION

    public void renovarSuscripcion(Long id) {

        Suscripcion suscripcion = obtenerSuscripcion(id);

        if (suscripcion.getEstado() == EstadoSuscripcion.CANCELADA
                || suscripcion.getEstado() == EstadoSuscripcion.SUSPENDIDA) {

            throw new IllegalArgumentException(
                    "No se puede renovar una suscripción cancelada o suspendida."
            );
        }

        LocalDate hoy = LocalDate.now();

        if (suscripcion.getFechaFin().isBefore(hoy)) {

            suscripcion.setFechaInicio(hoy);

            suscripcion.setFechaFin(
                    hoy.plusMonths(1).minusDays(1)
            );

        } else {

            suscripcion.setFechaFin(
                    suscripcion.getFechaFin().plusMonths(1)
            );
        }

        suscripcion.setEstado(
                suscripcion.getFechaInicio().isAfter(hoy)
                        ? EstadoSuscripcion.PENDIENTE
                        : EstadoSuscripcion.ACTIVA
        );

        suscripcionRepository.save(suscripcion);
    }

    // SUSPENDER O CANCELAR

    public void cambiarEstado(
            Long id,
            EstadoSuscripcion nuevoEstado) {

        if (nuevoEstado != EstadoSuscripcion.SUSPENDIDA
                && nuevoEstado != EstadoSuscripcion.CANCELADA) {

            throw new IllegalArgumentException(
                    "Estado no permitido para esta operación."
            );
        }

        Suscripcion suscripcion = obtenerSuscripcion(id);

        if (suscripcion.getEstado() == EstadoSuscripcion.CANCELADA) {
            throw new IllegalArgumentException(
                    "La suscripción ya está cancelada."
            );
        }

        suscripcion.setEstado(nuevoEstado);

        suscripcionRepository.save(suscripcion);
    }

    // ACTUALIZAR VENCIMIENTOS

    public void actualizarVencimientos() {

        LocalDate hoy = LocalDate.now();

        List<Suscripcion> vencidas =
                suscripcionRepository.findByEstadoAndFechaFinBefore(
                        EstadoSuscripcion.ACTIVA,
                        hoy
                );

        for (Suscripcion suscripcion : vencidas) {
            suscripcion.setEstado(EstadoSuscripcion.VENCIDA);
        }

        List<Suscripcion> pendientes =
                suscripcionRepository.findByEstadoAndFechaFinBefore(
                        EstadoSuscripcion.PENDIENTE,
                        hoy
                );

        for (Suscripcion suscripcion : pendientes) {
            suscripcion.setEstado(EstadoSuscripcion.VENCIDA);
        }

        suscripcionRepository.saveAll(vencidas);
        suscripcionRepository.saveAll(pendientes);

        // Activar suscripciones programadas cuya fecha ya comenzó.

        List<Suscripcion> programadas =
                suscripcionRepository.findAllByOrderByFechaCreacionDesc();

        for (Suscripcion suscripcion : programadas) {

            if (suscripcion.getEstado() == EstadoSuscripcion.PENDIENTE
                    && !suscripcion.getFechaInicio().isAfter(hoy)
                    && !suscripcion.getFechaFin().isBefore(hoy)) {

                suscripcion.setEstado(EstadoSuscripcion.ACTIVA);
            }
        
        }
        suscripcionRepository.saveAll(programadas);
    }

    // OBTENER SUSCRIPCION ACTIVA DE UNA EMPRESA

    @Transactional
    public Suscripcion obtenerSuscripcionActiva(Long empresaId) {

        actualizarVencimientos();

        return suscripcionRepository
                .findFirstByEmpresaIdAndEstadoAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqualOrderByFechaFinDesc(
                        empresaId,
                        EstadoSuscripcion.ACTIVA,
                        LocalDate.now(),
                        LocalDate.now()
                )
                .orElseThrow(() -> new IllegalStateException(
                        "Tu empresa no tiene una suscripción activa. Contacta con el administrador."
                ));
    }

    // VALIDAR LIMITE DE LOCALES

    public void validarPuedeCrearLocal(Long empresaId) {

        Suscripcion suscripcion = obtenerSuscripcionActiva(empresaId);

        Integer limite = suscripcion.getLimiteLocalesContratado();

        if (limite == null) {
            return;
        }

        long cantidad = localRepository.countByEmpresaIdAndActivoTrue(
                empresaId
        );

        if (cantidad >= limite) {
            throw new IllegalStateException(
                    "Has alcanzado el límite de "
                            + limite
                            + " locales de tu plan "
                            + suscripcion.getPlan().getNombre()
                            + ". Actualiza tu suscripción para crear más locales."
            );
        }
    }

    // VALIDAR LIMITE DE USUARIOS

    public void validarPuedeCrearUsuario(Long empresaId) {

    Suscripcion suscripcion = obtenerSuscripcionActiva(empresaId);

    Integer limite = suscripcion.getLimiteUsuariosContratado();

    if (limite == null) {
        return;
    }

    long cantidad = usuarioRepository.countByEmpresaId(empresaId);

    if (cantidad >= limite) {
        throw new IllegalStateException(
                "Has alcanzado el límite de "
                        + limite
                        + " usuarios de tu plan "
                        + suscripcion.getPlan().getNombre()
                        + ". Actualiza tu suscripción."
        );
    }
}
}