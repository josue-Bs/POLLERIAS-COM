
package com.pollerias.service;

import com.pollerias.entity.*;
import com.pollerias.entity.enums.EstadoPedido;
import com.pollerias.repository.*;
import com.pollerias.security.TenantSecurityService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class DashboardService {

    private final PedidoRepository pedidoRepository;
    private final RecetaRepository recetaRepository;
    private final LocalRepository localRepository;
    private final TenantSecurityService tenantSecurity;

    public DashboardService(PedidoRepository pedidoRepository, RecetaRepository recetaRepository,
                            LocalRepository localRepository, TenantSecurityService tenantSecurity) {
        this.pedidoRepository = pedidoRepository;
        this.recetaRepository = recetaRepository;
        this.localRepository = localRepository;
        this.tenantSecurity = tenantSecurity;
    }

    public Map<String, Object> obtenerIndicadores(Long localFiltroId, LocalDate fechaInicio, LocalDate fechaFin) {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        LocalDate inicio = fechaInicio != null ? fechaInicio : LocalDate.now();
        LocalDate fin = fechaFin != null ? fechaFin : LocalDate.now();
        LocalDateTime dtInicio = inicio.atStartOfDay();
        LocalDateTime dtFin = fin.plusDays(1).atStartOfDay().minusSeconds(1);

        List<Pedido> pedidos;
        if (localFiltroId != null) {
            tenantSecurity.validarAccesoLocal(localFiltroId);
            pedidos = pedidoRepository.findByEmpresaIdAndLocalIdAndEstadoAndFechaHoraBetween(
                    empresaId, localFiltroId, EstadoPedido.PAGADO, dtInicio, dtFin);
        } else {
            pedidos = pedidoRepository.findByEmpresaIdAndEstadoAndFechaHoraBetween(
                    empresaId, EstadoPedido.PAGADO, dtInicio, dtFin);
        }

        BigDecimal ventasNetas = BigDecimal.ZERO;
        BigDecimal costoTeoricoTotal = BigDecimal.ZERO;
        Map<Long, BigDecimal> costoPorProducto = new HashMap<>();
        for (Receta r : recetaRepository.findByEmpresaIdOrderByProductoNombreAsc(empresaId)) {
            costoPorProducto.put(r.getProducto().getId(), r.getCostoTeorico());
        }

        Map<String, Integer> cantidadPorProducto = new HashMap<>();
        Map<String, BigDecimal> ventaPorProducto = new HashMap<>();
        Map<String, BigDecimal> ventaPorLocal = new LinkedHashMap<>();

        for (Local l : localRepository.findByEmpresaIdOrderByIdAsc(empresaId)) {
            ventaPorLocal.put(l.getNombre(), BigDecimal.ZERO);
        }

        for (Pedido p : pedidos) {
            ventasNetas = ventasNetas.add(p.getTotal());
            String nombreLocal = p.getLocal().getNombre();
            ventaPorLocal.put(nombreLocal, ventaPorLocal.getOrDefault(nombreLocal, BigDecimal.ZERO).add(p.getTotal()));

            for (DetallePedido d : p.getDetalles()) {
                String nombreProd = d.getProducto().getNombre();
                cantidadPorProducto.put(nombreProd, cantidadPorProducto.getOrDefault(nombreProd, 0) + d.getCantidad());
                ventaPorProducto.put(nombreProd, ventaPorProducto.getOrDefault(nombreProd, BigDecimal.ZERO).add(d.getSubtotal()));

                BigDecimal costoUnit = costoPorProducto.getOrDefault(d.getProducto().getId(), BigDecimal.ZERO);
                costoTeoricoTotal = costoTeoricoTotal.add(costoUnit.multiply(BigDecimal.valueOf(d.getCantidad())));
            }
        }

        int totalPedidos = pedidos.size();
        BigDecimal ticketPromedio = totalPedidos > 0
                ? ventasNetas.divide(BigDecimal.valueOf(totalPedidos), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        BigDecimal margenBrutoEstimado = ventasNetas.subtract(costoTeoricoTotal);

        List<Map<String, Object>> topProductos = cantidadPorProducto.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(5)
                .map(e -> {
                    Map<String, Object> row = new HashMap<>();
                    row.put("nombre", e.getKey());
                    row.put("cantidad", e.getValue());
                    row.put("total", ventaPorProducto.getOrDefault(e.getKey(), BigDecimal.ZERO));
                    return row;
                })
                .toList();

        Map<String, Object> res = new HashMap<>();
        res.put("ventasNetas", ventasNetas);
        res.put("totalPedidos", totalPedidos);
        res.put("ticketPromedio", ticketPromedio);
        res.put("costoTeoricoTotal", costoTeoricoTotal);
        res.put("margenBrutoEstimado", margenBrutoEstimado);
        res.put("ventaPorLocal", ventaPorLocal);
        res.put("topProductos", topProductos);
        res.put("fechaInicio", inicio);
        res.put("fechaFin", fin);
        return res;
    }
}