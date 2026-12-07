package com.pollerias.security.superadmin;

import com.pollerias.entity.Suscripcion;
import com.pollerias.entity.PagoSuscripcion;
import com.pollerias.entity.enums.EstadoSuscripcion;

import com.pollerias.repository.EmpresaRepository;
import com.pollerias.repository.LocalRepository;
import com.pollerias.repository.UsuarioRepository;
import com.pollerias.repository.SuscripcionRepository;
import com.pollerias.repository.PagoSuscripcionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class SuperAdminDashboardService {

    private final EmpresaRepository empresaRepository;
    private final UsuarioRepository usuarioRepository;
    private final LocalRepository localRepository;
    private final SuscripcionRepository suscripcionRepository;
    private final PagoSuscripcionRepository pagoRepository;

    public SuperAdminDashboardService(
            EmpresaRepository empresaRepository,
            UsuarioRepository usuarioRepository,
            LocalRepository localRepository,
            SuscripcionRepository suscripcionRepository,
            PagoSuscripcionRepository pagoRepository
    ) {
        this.empresaRepository = empresaRepository;
        this.usuarioRepository = usuarioRepository;
        this.localRepository = localRepository;
        this.suscripcionRepository = suscripcionRepository;
        this.pagoRepository = pagoRepository;
    }

    public long obtenerTotalEmpresas() {
        return empresaRepository.count();
    }

    public long obtenerTotalUsuarios() {
        return usuarioRepository.count();
    }

    public long obtenerTotalLocales() {
        return localRepository.count();
    }

    public long obtenerEmpresasActivas() {

        return suscripcionRepository.contarEmpresasConSuscripcionActiva(
                EstadoSuscripcion.ACTIVA,
                LocalDate.now()
        );
    }

    public long obtenerSuscripcionesVencidas() {

        return suscripcionRepository.countByEstado(
                EstadoSuscripcion.VENCIDA
        );
    }

    public BigDecimal obtenerIngresosDelMes() {

        LocalDate hoy = LocalDate.now();

        LocalDateTime inicio = hoy
                .withDayOfMonth(1)
                .atStartOfDay();

        LocalDateTime fin = hoy
                .withDayOfMonth(1)
                .plusMonths(1)
                .atStartOfDay();

        BigDecimal ingresos =
                pagoRepository.calcularIngresosEntreFechas(
                        inicio,
                        fin
                );

        return ingresos != null ? ingresos : BigDecimal.ZERO;
    }

    public long obtenerTotalPagos() {
        return pagoRepository.count();
    }

    public List<Suscripcion> obtenerProximosVencimientos() {

        LocalDate hoy = LocalDate.now();

        return suscripcionRepository.buscarProximosVencimientos(
                EstadoSuscripcion.ACTIVA,
                hoy,
                hoy.plusDays(7)
        );
    }

    public List<PagoSuscripcion> obtenerUltimosPagos() {

        return pagoRepository.findTop10ByOrderByFechaHoraDesc();
    }
}