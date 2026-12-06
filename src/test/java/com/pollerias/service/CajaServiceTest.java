package com.pollerias.service;

import com.pollerias.entity.*;
import com.pollerias.entity.enums.*;
import com.pollerias.repository.*;
import com.pollerias.security.TenantSecurityService;
import com.pollerias.security.UsuarioPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CajaServiceTest {

    @Mock private CajaRepository cajaRepository;
    @Mock private PagoRepository pagoRepository;
    @Mock private MovimientoCajaRepository movimientoCajaRepository;
    @Mock private PedidoRepository pedidoRepository;
    @Mock private MesaRepository mesaRepository;
    @Mock private TenantSecurityService tenantSecurity;
    @Mock private AuditoriaYAlertaService auditoriaService;

    @InjectMocks
    private CajaService cajaService;

    @Test
    void cerrarCajaConDiferenciaGeneraAlertaYAuditoria() {
        Empresa emp = new Empresa(); emp.setId(1L);
        Local loc = new Local(); loc.setId(10L); loc.setNombre("Local Central");
        Usuario usr = new Usuario(); usr.setId(3L);
        UsuarioPrincipal principal = new UsuarioPrincipal(3L, 1L, "Dorado", 10L, "Central", RolNombre.CAJERO, "Rosa", "c@d.pe", "x", true);

        Caja caja = new Caja();
        caja.setId(50L);
        caja.setEmpresa(emp);
        caja.setLocal(loc);
        caja.setSaldoInicial(new BigDecimal("100.00"));
        caja.setEstado(EstadoCaja.ABIERTA);

        Pago pagoEfectivo = new Pago();
        pagoEfectivo.setMonto(new BigDecimal("50.00"));
        pagoEfectivo.setMedioPago(MedioPago.EFECTIVO);

        when(tenantSecurity.getPrincipalActual()).thenReturn(principal);
        when(tenantSecurity.getLocalActivo()).thenReturn(loc);
        when(tenantSecurity.getUsuarioActual()).thenReturn(usr);
        when(cajaRepository.findFirstByEmpresaIdAndLocalIdAndEstadoOrderByFechaAperturaDesc(1L, 10L, EstadoCaja.ABIERTA))
                .thenReturn(Optional.of(caja));
        when(pagoRepository.findByCajaIdOrderByFechaHoraDesc(50L)).thenReturn(List.of(pagoEfectivo));
        when(movimientoCajaRepository.findByCajaIdOrderByFechaHoraDesc(50L)).thenReturn(Collections.emptyList());
        when(cajaRepository.save(any(Caja.class))).thenAnswer(i -> i.getArgument(0));

        Caja cerrada = cajaService.cerrarCaja(new BigDecimal("140.00"));

        assertEquals(new BigDecimal("150.00"), cerrada.getSaldoEsperado());
        assertEquals(new BigDecimal("-10.00"), cerrada.getDiferencia());
        assertEquals(EstadoCaja.CERRADA, cerrada.getEstado());
        verify(auditoriaService).crearAlerta(eq(emp), eq(loc), eq(TipoAlerta.DIFERENCIA_CAJA), anyString());
    }
}