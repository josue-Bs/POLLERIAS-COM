
package com.pollerias.service;

import com.pollerias.entity.*;
import com.pollerias.repository.*;
import com.pollerias.security.TenantSecurityService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CatalogoYRecetaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final RecetaRepository recetaRepository;
    private final InsumoRepository insumoRepository;
    private final InventarioRepository inventarioRepository;
    private final TenantSecurityService tenantSecurity;
    private final AuditoriaYAlertaService auditoriaService;

    public CatalogoYRecetaService(CategoriaRepository categoriaRepository,
                                  ProductoRepository productoRepository,
                                  RecetaRepository recetaRepository,
                                  InsumoRepository insumoRepository,
                                  InventarioRepository inventarioRepository,
                                  TenantSecurityService tenantSecurity,
                                  AuditoriaYAlertaService auditoriaService) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.recetaRepository = recetaRepository;
        this.insumoRepository = insumoRepository;
        this.inventarioRepository = inventarioRepository;
        this.tenantSecurity = tenantSecurity;
        this.auditoriaService = auditoriaService;
    }

    public List<Categoria> listarCategorias() {
        return categoriaRepository.findByEmpresaIdAndActivaTrueOrderByNombreAsc(
                tenantSecurity.getPrincipalActual().getEmpresaId());
    }

    public List<Producto> listarProductos() {
        return productoRepository.findByEmpresaIdOrderByNombreAsc(
                tenantSecurity.getPrincipalActual().getEmpresaId());
    }

    public List<Producto> listarProductosDisponibles() {
        return productoRepository.findByEmpresaIdAndDisponibleTrueOrderByCategoriaNombreAscNombreAsc(
                tenantSecurity.getPrincipalActual().getEmpresaId());
    }

    public List<Receta> listarRecetas() {
        return recetaRepository.findByEmpresaIdOrderByProductoNombreAsc(
                tenantSecurity.getPrincipalActual().getEmpresaId());
    }

    @Transactional
    public Categoria crearCategoria(String nombre) {
        Empresa empresa = tenantSecurity.getEmpresaActual();
        Categoria cat = new Categoria();
        cat.setEmpresa(empresa);
        cat.setNombre(nombre.trim());
        cat.setActiva(true);
        return categoriaRepository.save(cat);
    }

    @Transactional
    public Producto crearProducto(Long categoriaId, String nombre, BigDecimal precio) {
        Empresa empresa = tenantSecurity.getEmpresaActual();
        Categoria cat = categoriaRepository.findByIdAndEmpresaId(categoriaId, empresa.getId())
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada en la empresa."));
        Producto p = new Producto();
        p.setEmpresa(empresa);
        p.setCategoria(cat);
        p.setNombre(nombre.trim());
        p.setPrecio(precio);
        p.setDisponible(true);
        p = productoRepository.save(p);
        auditoriaService.registrarAuditoria("CREAR_PRODUCTO", "Producto", p.getId(),
                p.getNombre() + " S/ " + p.getPrecio(), "Catálogo");
        return p;
    }

    @Transactional
    public void actualizarPrecio(Long productoId, BigDecimal nuevoPrecio, String motivo) {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Producto p = productoRepository.findByIdAndEmpresaId(productoId, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));
        BigDecimal anterior = p.getPrecio();
        p.setPrecio(nuevoPrecio);
        productoRepository.save(p);
        auditoriaService.registrarAuditoria("CAMBIO_PRECIO", "Producto", p.getId(),
                p.getNombre() + ": S/ " + anterior + " -> S/ " + nuevoPrecio,
                motivo != null && !motivo.isBlank() ? motivo : "Actualización de tarifa");
    }

    @Transactional
    public void toggleDisponibilidad(Long productoId) {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Producto p = productoRepository.findByIdAndEmpresaId(productoId, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));
        p.setDisponible(!p.isDisponible());
        productoRepository.save(p);
    }

    @Transactional
    public Receta agregarInsumoAReceta(Long productoId, BigDecimal rendimiento, Long insumoId, BigDecimal cantidad) {
        Empresa empresa = tenantSecurity.getEmpresaActual();
        Producto producto = productoRepository.findByIdAndEmpresaId(productoId, empresa.getId())
                .orElseThrow(() -> new IllegalArgumentException("Producto no pertenece a su empresa."));
        Insumo insumo = insumoRepository.findByIdAndEmpresaId(insumoId, empresa.getId())
                .orElseThrow(() -> new IllegalArgumentException("Insumo no pertenece a su empresa."));

        if (rendimiento == null || rendimiento.compareTo(BigDecimal.ZERO) <= 0) {
            rendimiento = BigDecimal.ONE;
        }
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La cantidad de insumo debe ser mayor a cero.");
        }

        Receta receta = recetaRepository.findByProductoIdAndEmpresaId(productoId, empresa.getId())
                .orElseGet(() -> {
                    Receta r = new Receta();
                    r.setEmpresa(empresa);
                    r.setProducto(producto);
                    return r;
                });

        receta.setRendimiento(rendimiento);

        DetalleReceta detalleExistente = receta.getDetalles().stream()
                .filter(d -> d.getInsumo().getId().equals(insumoId))
                .findFirst().orElse(null);

        if (detalleExistente != null) {
            detalleExistente.setCantidad(cantidad);
        } else {
            DetalleReceta dr = new DetalleReceta();
            dr.setReceta(receta);
            dr.setInsumo(insumo);
            dr.setCantidad(cantidad);
            receta.getDetalles().add(dr);
        }

        recalcularCostoReceta(receta);
        receta = recetaRepository.save(receta);

        auditoriaService.registrarAuditoria("ACTUALIZAR_RECETA", "Receta", receta.getId(),
                "Producto: " + producto.getNombre() + " | Insumo: " + insumo.getNombre() + " (" + cantidad + ")",
                "Estandarización de porciones");
        return receta;
    }

    public void recalcularCostoReceta(Receta receta) {
        BigDecimal costoTotal = BigDecimal.ZERO;
        for (DetalleReceta d : receta.getDetalles()) {
            BigDecimal costoInsumo = d.getInsumo().getCostoUnitarioActual() != null
                    ? d.getInsumo().getCostoUnitarioActual() : BigDecimal.ZERO;
            costoTotal = costoTotal.add(d.getCantidad().multiply(costoInsumo));
        }
        BigDecimal rend = receta.getRendimiento().compareTo(BigDecimal.ZERO) > 0
                ? receta.getRendimiento() : BigDecimal.ONE;
        receta.setCostoTeorico(costoTotal.divide(rend, 2, RoundingMode.HALF_UP));
    }

    public Map<Long, Integer> calcularPorcionesPosiblesPorReceta() {
        Long empresaId = tenantSecurity.getPrincipalActual().getEmpresaId();
        Local local = tenantSecurity.getLocalActivo();
        List<Receta> recetas = recetaRepository.findByEmpresaIdOrderByProductoNombreAsc(empresaId);
        Map<Long, BigDecimal> stockPorInsumo = new HashMap<>();
        for (Inventario inv : inventarioRepository.findByEmpresaIdAndLocalIdOrderByInsumoNombreAsc(empresaId, local.getId())) {
            stockPorInsumo.put(inv.getInsumo().getId(), inv.getStockActual());
        }

        Map<Long, Integer> resultado = new HashMap<>();
        for (Receta r : recetas) {
            if (r.getDetalles().isEmpty()) {
                resultado.put(r.getId(), 0);
                continue;
            }
            int minPorciones = Integer.MAX_VALUE;
            for (DetalleReceta d : r.getDetalles()) {
                BigDecimal stock = stockPorInsumo.getOrDefault(d.getInsumo().getId(), BigDecimal.ZERO);
                BigDecimal porcionNecesaria = d.getCantidad().divide(r.getRendimiento(), 4, RoundingMode.CEILING);
                if (porcionNecesaria.compareTo(BigDecimal.ZERO) > 0) {
                    int posibles = stock.divide(porcionNecesaria, 0, RoundingMode.FLOOR).intValue();
                    minPorciones = Math.min(minPorciones, Math.max(0, posibles));
                }
            }
            resultado.put(r.getId(), minPorciones == Integer.MAX_VALUE ? 0 : minPorciones);
        }
        return resultado;
    }
}