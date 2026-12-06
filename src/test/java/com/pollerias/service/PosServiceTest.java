package com.pollerias.service;

import com.pollerias.entity.*;
import com.pollerias.entity.enums.EstadoMesa;
import com.pollerias.entity.enums.EstadoPedido;
import com.pollerias.repository.*;
import com.pollerias.security.TenantSecurityService;
import com.pollerias.security.UsuarioPrincipal;
import com.pollerias.entity.enums.RolNombre;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PosServiceTest {

    @Mock private MesaRepository mesaRepository;
    @Mock private PedidoRepository pedidoRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private ComandaRepository comandaRepository;
    @Mock private InventarioService inventarioService;
    @Mock private TenantSecurityService tenantSecurity;
    @Mock private AuditoriaYAlertaService auditoriaService;

    @InjectMocks
    private PosService posService;

    @Test
    void agregarProductoCreaPedidoYOcupaMesa() {
        Empresa emp = new Empresa(); emp.setId(1L);
        Local loc = new Local(); loc.setId(10L); loc.setEmpresa(emp);
        Usuario usr = new Usuario(); usr.setId(5L);
        Mesa mesa = new Mesa(); mesa.setId(20L); mesa.setNumero(1); mesa.setEstado(EstadoMesa.LIBRE);
        Producto prod = new Producto(); prod.setId(30L); prod.setNombre("1/4 Pollo"); prod.setPrecio(new BigDecimal("21.00")); prod.setDisponible(true);
        UsuarioPrincipal principal = new UsuarioPrincipal(5L, 1L, "Dorado", 10L, "Central", RolNombre.MOZO, "Mozo", "m@d.pe", "x", true);

        when(tenantSecurity.getPrincipalActual()).thenReturn(principal);
        when(tenantSecurity.getEmpresaActual()).thenReturn(emp);
        when(tenantSecurity.getLocalActivo()).thenReturn(loc);
        when(tenantSecurity.getUsuarioActual()).thenReturn(usr);
        when(mesaRepository.findByIdAndEmpresaIdAndLocalId(20L, 1L, 10L)).thenReturn(Optional.of(mesa));
        when(productoRepository.findByIdAndEmpresaId(30L, 1L)).thenReturn(Optional.of(prod));
        when(pedidoRepository.findFirstByEmpresaIdAndLocalIdAndMesaIdAndEstadoInOrderByFechaHoraDesc(any(), any(), any(), any()))
                .thenReturn(Optional.empty());
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));

        Pedido pedido = posService.agregarProductoAMesa(20L, 30L, 2, "Sin ají");

        assertEquals(new BigDecimal("42.00"), pedido.getTotal());
        assertEquals(EstadoPedido.ABIERTO, pedido.getEstado());
        assertEquals(EstadoMesa.OCUPADA, mesa.getEstado());
        verify(mesaRepository).save(mesa);
    }
}