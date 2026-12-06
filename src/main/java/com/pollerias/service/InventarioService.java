
package com.pollerias.service;

import com.pollerias.entity.*;
import com.pollerias.entity.enums.TipoAlerta;
import com.pollerias.entity.enums.TipoMovimientoInventario;
import com.pollerias.repository.*;
import com.pollerias.security.TenantSecurityService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class InventarioService {

    private final InsumoRepository insumoRepository;
    private final ProveedorRepository proveedorRepository;
    private final CompraRepository compraRepository;
    private final InventarioRepository inventarioRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    private final RecetaRepository recetaRepository;
    private final TenantSecurityService tenantSecurity;
    private final AuditoriaYAlertaService auditoriaService;

    public InventarioService(InsumoRepository insumoRepository, ProveedorRepository proveedorRepository,
                             CompraRepository compraRepository, InventarioRepository inventarioRepository,
                             MovimientoInventarioRepository movimientoRepository, RecetaRepository recetaRepository,
                             TenantSecurityService tenantSecurity, AuditoriaYAlertaService auditoriaService) {
        this.insumoRepository = insumoRepository;
        this.proveedorRepository = proveedorRepository;
        this.compraRepository = compraRepository;
        this.inventarioRepository = inventarioRepository;
        this.movimientoRepository = movimientoRepository;
        this.recetaRepository = recetaRepository;
        this.tenantSecurity = tenantSecurity;
        this.auditoriaService = auditoriaService;
    }

    public List<Insumo> listarInsumos() {
        return insumoRepository.findByEmpresaIdOrderByNombreAsc(tenantSecurity.getPrincipalActual().getEmpresaId());
    }

    public List<Proveedor> listarProveedores() {
        return proveedorRepository.findByEmpresaIdOrderByNombreAsc(tenantSecurity.getPrincipalActual().getEmpresaId());
    }

    public List<Inventario> listarInventarioLocalActivo() {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Local local = tenantSecurity.getLocalActivo();
        return inventarioRepository.findByEmpresaIdAndLocalIdOrderByInsumoNombreAsc(empresaId, local.getId());
    }

    public List<Compra> listarComprasLocalActivo() {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Local local = tenantSecurity.getLocalActivo();
        return compraRepository.findTop30ByEmpresaIdAndLocalIdOrderByFechaDesc(empresaId, local.getId());
    }

    public List<MovimientoInventario> listarMovimientosLocalActivo() {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Local local = tenantSecurity.getLocalActivo();
        return movimientoRepository.findTop40ByEmpresaIdAndLocalIdOrderByFechaHoraDesc(empresaId, local.getId());
    }

    @Transactional
    public Insumo crearInsumo(String nombre, String unidadMedida, BigDecimal stockMinimo, BigDecimal costoInicial) {
        Empresa empresa = tenantSecurity.getEmpresaActual();
        Insumo insumo = new Insumo();
        insumo.setEmpresa(empresa);
        insumo.setNombre(nombre.trim());
        insumo.setUnidadMedida(unidadMedida.trim());
        insumo.setStockMinimo(stockMinimo != null ? stockMinimo : BigDecimal.ZERO);
        insumo.setCostoUnitarioActual(costoInicial != null ? costoInicial : BigDecimal.ZERO);
        return insumoRepository.save(insumo);
    }

    @Transactional
    public Proveedor crearProveedor(String nombre, String ruc, String telefono) {
        Empresa empresa = tenantSecurity.getEmpresaActual();
        Proveedor p = new Proveedor();
        p.setEmpresa(empresa);
        p.setNombre(nombre.trim());
        p.setRuc(ruc);
        p.setTelefono(telefono);
        return proveedorRepository.save(p);
    }

    @Transactional
    public Compra registrarCompra(Long proveedorId, Long insumoId, BigDecimal cantidad, BigDecimal costoUnitario, String observacion) {
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La cantidad comprada debe ser mayor a cero.");
        }
        if (costoUnitario == null || costoUnitario.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El costo unitario no puede ser negativo.");
        }
        Empresa empresa = tenantSecurity.getEmpresaActual();
        Local local = tenantSecurity.getLocalActivo();
        Usuario usuario = tenantSecurity.getUsuarioActual();

        Proveedor proveedor = proveedorRepository.findByIdAndEmpresaId(proveedorId, empresa.getId())
                .orElseThrow(() -> new IllegalArgumentException("Proveedor no encontrado."));
        Insumo insumo = insumoRepository.findByIdAndEmpresaId(insumoId, empresa.getId())
                .orElseThrow(() -> new IllegalArgumentException("Insumo no encontrado."));

        Compra compra = new Compra();
        compra.setEmpresa(empresa);
        compra.setLocal(local);
        compra.setProveedor(proveedor);
        compra.setUsuario(usuario);
        compra.setObservacion(observacion);

        DetalleCompra det = new DetalleCompra();
        det.setCompra(compra);
        det.setInsumo(insumo);
        det.setCantidad(cantidad);
        det.setCostoUnitario(costoUnitario);
        det.setSubtotal(cantidad.multiply(costoUnitario).setScale(2, RoundingMode.HALF_UP));

        compra.getDetalles().add(det);
        compra.setTotal(det.getSubtotal());
        compra = compraRepository.save(compra);

        insumo.setCostoUnitarioActual(costoUnitario);
        insumoRepository.save(insumo);

        Inventario inv = obtenerOCrearInventario(empresa, local, insumo);
        BigDecimal anterior = inv.getStockActual();
        inv.setStockActual(inv.getStockActual().add(cantidad));
        inv.setStockTeorico(inv.getStockTeorico().add(cantidad));
        inventarioRepository.save(inv);

        registrarMovimiento(empresa, local, insumo, usuario, TipoMovimientoInventario.COMPRA,
                cantidad, anterior, inv.getStockActual(), "Compra #" + compra.getId());

        return compra;
    }

    @Transactional
    public void registrarMermaOAjuste(Long insumoId, TipoMovimientoInventario tipo, BigDecimal cantidad, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo es obligatorio para mermas o ajustes.");
        }
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }

        Empresa empresa = tenantSecurity.getEmpresaActual();
        Local local = tenantSecurity.getLocalActivo();
        Usuario usuario = tenantSecurity.getUsuarioActual();
        Insumo insumo = insumoRepository.findByIdAndEmpresaId(insumoId, empresa.getId())
                .orElseThrow(() -> new IllegalArgumentException("Insumo no encontrado."));

        Inventario inv = obtenerOCrearInventario(empresa, local, insumo);
        BigDecimal anterior = inv.getStockActual();
        BigDecimal nuevo = (tipo == TipoMovimientoInventario.MERMA)
                ? anterior.subtract(cantidad)
                : anterior.add(cantidad);
        if (nuevo.compareTo(BigDecimal.ZERO) < 0) {
            nuevo = BigDecimal.ZERO;
        }
        inv.setStockActual(nuevo);
        inv.setStockTeorico(nuevo);
        inventarioRepository.save(inv);

        registrarMovimiento(empresa, local, insumo, usuario, tipo, cantidad, anterior, nuevo, motivo);
        auditoriaService.registrarAuditoria("INVENTARIO_" + tipo.name(), "Inventario", inv.getId(),
                insumo.getNombre() + ": " + anterior + " -> " + nuevo, motivo);
        verificarStockMinimo(empresa, local, insumo, inv);
    }

    @Transactional
    public void registrarConteoFisico(Long insumoId, BigDecimal conteoFisico, String motivo) {
        if (conteoFisico == null || conteoFisico.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El conteo físico no puede ser negativo.");
        }
        Empresa empresa = tenantSecurity.getEmpresaActual();
        Local local = tenantSecurity.getLocalActivo();
        Usuario usuario = tenantSecurity.getUsuarioActual();
        Insumo insumo = insumoRepository.findByIdAndEmpresaId(insumoId, empresa.getId())
                .orElseThrow(() -> new IllegalArgumentException("Insumo no encontrado."));

        Inventario inv = obtenerOCrearInventario(empresa, local, insumo);
        BigDecimal teorico = inv.getStockTeorico();
        BigDecimal diferencia = conteoFisico.subtract(teorico);

        inv.setStockActual(conteoFisico);
        inventarioRepository.save(inv);

        String detalleMotivo = (motivo != null && !motivo.isBlank() ? motivo + " | " : "")
                + "Teórico: " + teorico + ", Físico: " + conteoFisico + ", Dif: " + diferencia;

        registrarMovimiento(empresa, local, insumo, usuario, TipoMovimientoInventario.CONTEO_FISICO,
                diferencia.abs(), teorico, conteoFisico, detalleMotivo);

        auditoriaService.registrarAuditoria("CONTEO_FISICO", "Inventario", inv.getId(),
                insumo.getNombre() + " -> " + detalleMotivo,
                motivo != null && !motivo.isBlank() ? motivo : "Conteo de inventario");

        verificarStockMinimo(empresa, local, insumo, inv);
    }

    @Transactional
    public void descontarConsumoTeorico(Empresa empresa, Local local, Usuario usuario, Producto producto, int cantidadVendida, Long pedidoId) {
        recetaRepository.findByProductoIdAndEmpresaId(producto.getId(), empresa.getId()).ifPresent(receta -> {
            BigDecimal rend = receta.getRendimiento().compareTo(BigDecimal.ZERO) > 0
                    ? receta.getRendimiento() : BigDecimal.ONE;
            for (DetalleReceta dr : receta.getDetalles()) {
                BigDecimal consumo = dr.getCantidad()
                        .multiply(BigDecimal.valueOf(cantidadVendida))
                        .divide(rend, 3, RoundingMode.HALF_UP);

                Inventario inv = obtenerOCrearInventario(empresa, local, dr.getInsumo());
                BigDecimal anterior = inv.getStockTeorico();
                BigDecimal nuevoTeorico = anterior.subtract(consumo);
                if (nuevoTeorico.compareTo(BigDecimal.ZERO) < 0) {
                    nuevoTeorico = BigDecimal.ZERO;
                }
                inv.setStockTeorico(nuevoTeorico);
                BigDecimal nuevoActual = inv.getStockActual().subtract(consumo);
                inv.setStockActual(nuevoActual.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : nuevoActual);
                inventarioRepository.save(inv);

                registrarMovimiento(empresa, local, dr.getInsumo(), usuario,
                        TipoMovimientoInventario.CONSUMO_VENTA, consumo, anterior, inv.getStockTeorico(),
                        "Pedido #" + pedidoId + " (" + producto.getNombre() + " x" + cantidadVendida + ")");

                verificarStockMinimo(empresa, local, dr.getInsumo(), inv);
            }
        });
    }

    private void verificarStockMinimo(Empresa empresa, Local local, Insumo insumo, Inventario inv) {
        if (insumo.getStockMinimo() != null && inv.getStockActual().compareTo(insumo.getStockMinimo()) <= 0) {
            auditoriaService.crearAlerta(empresa, local, TipoAlerta.STOCK_BAJO,
                    "Stock bajo en " + local.getNombre() + ": " + insumo.getNombre()
                            + " (" + inv.getStockActual() + " " + insumo.getUnidadMedida()
                            + " <= mínimo " + insumo.getStockMinimo() + ")");
        }
    }

    private Inventario obtenerOCrearInventario(Empresa empresa, Local local, Insumo insumo) {
        return inventarioRepository.findByEmpresaIdAndLocalIdAndInsumoId(empresa.getId(), local.getId(), insumo.getId())
                .orElseGet(() -> {
                    Inventario nuevo = new Inventario();
                    nuevo.setEmpresa(empresa);
                    nuevo.setLocal(local);
                    nuevo.setInsumo(insumo);
                    nuevo.setStockActual(BigDecimal.ZERO);
                    nuevo.setStockTeorico(BigDecimal.ZERO);
                    return inventarioRepository.save(nuevo);
                });
    }

    private void registrarMovimiento(Empresa empresa, Local local, Insumo insumo, Usuario usuario,
                                     TipoMovimientoInventario tipo, BigDecimal cantidad,
                                     BigDecimal anterior, BigDecimal nuevo, String motivo) {
        MovimientoInventario mov = new MovimientoInventario();
        mov.setEmpresa(empresa);
        mov.setLocal(local);
        mov.setInsumo(insumo);
        mov.setUsuario(usuario);
        mov.setTipo(tipo);
        mov.setCantidad(cantidad);
        mov.setStockAnterior(anterior);
        mov.setStockNuevo(nuevo);
        mov.setMotivo(motivo);
        movimientoRepository.save(mov);
    }
}