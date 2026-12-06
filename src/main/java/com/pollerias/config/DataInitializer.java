
package com.pollerias.config;

import com.pollerias.entity.*;
import com.pollerias.entity.enums.EstadoMesa;
import com.pollerias.entity.enums.RolNombre;
import com.pollerias.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final EmpresaRepository empresaRepository;
    private final LocalRepository localRepository;
    private final UsuarioRepository usuarioRepository;
    private final MesaRepository mesaRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final InsumoRepository insumoRepository;
    private final ProveedorRepository proveedorRepository;
    private final InventarioRepository inventarioRepository;
    private final RecetaRepository recetaRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RolRepository rolRepository, EmpresaRepository empresaRepository,
                           LocalRepository localRepository, UsuarioRepository usuarioRepository,
                           MesaRepository mesaRepository, CategoriaRepository categoriaRepository,
                           ProductoRepository productoRepository, InsumoRepository insumoRepository,
                           ProveedorRepository proveedorRepository, InventarioRepository inventarioRepository,
                           RecetaRepository recetaRepository, PasswordEncoder passwordEncoder) {
        this.rolRepository = rolRepository;
        this.empresaRepository = empresaRepository;
        this.localRepository = localRepository;
        this.usuarioRepository = usuarioRepository;
        this.mesaRepository = mesaRepository;
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.insumoRepository = insumoRepository;
        this.proveedorRepository = proveedorRepository;
        this.inventarioRepository = inventarioRepository;
        this.recetaRepository = recetaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (empresaRepository.count() > 0) {
            return;
        }

        Map<RolNombre, Rol> roles = new EnumMap<>(RolNombre.class);
        for (RolNombre rn : RolNombre.values()) {
            Rol r = new Rol();
            r.setNombre(rn);
            r.setDescripcion("Rol operativo: " + rn.name());
            roles.put(rn, rolRepository.save(r));
        }

        // EMPRESA 1: Polleria piloto con 2 locales (multisede)
        Empresa e1 = new Empresa();
        e1.setRazonSocial("Polleria El Dorado SAC");
        e1.setRuc("20601234561");
        e1 = empresaRepository.save(e1);

        Local l1 = crearLocal(e1, "Local Central", "Av. Los Alamos 245, Lima", 8);
        Local l2 = crearLocal(e1, "Local Norte", "Av. Universitaria 1120, Lima", 6);

        crearUsuario(e1, l1, roles.get(RolNombre.PROPIETARIO), "Carlos Mendoza", "dueno@eldorado.pe", "123456");
        crearUsuario(e1, l1, roles.get(RolNombre.ADMINISTRADOR), "Lucia Paredes", "admin@eldorado.pe", "123456");
        crearUsuario(e1, l1, roles.get(RolNombre.CAJERO), "Rosa Quispe", "caja@eldorado.pe", "123456");
        crearUsuario(e1, l1, roles.get(RolNombre.MOZO), "Luis Torres", "mozo@eldorado.pe", "123456");
        crearUsuario(e1, l1, roles.get(RolNombre.COCINA), "Jorge Vargas", "cocina@eldorado.pe", "123456");
        crearUsuario(e1, l1, roles.get(RolNombre.ALMACEN), "Ana Flores", "almacen@eldorado.pe", "123456");

        Categoria cPollos = crearCategoria(e1, "Pollos a la Brasa");
        Categoria cBebidas = crearCategoria(e1, "Bebidas");
        Categoria cGuarniciones = crearCategoria(e1, "Guarniciones");

        Producto pEntero = crearProducto(e1, cPollos, "1 Pollo a la Brasa + Papas + Ensalada", new BigDecimal("68.00"));
        Producto pMedio = crearProducto(e1, cPollos, "1/2 Pollo a la Brasa + Papas + Ensalada", new BigDecimal("38.00"));
        Producto pCuarto = crearProducto(e1, cPollos, "1/4 Pollo a la Brasa + Papas + Ensalada", new BigDecimal("21.00"));
        Producto pInca = crearProducto(e1, cBebidas, "Inca Kola 1.5L", new BigDecimal("12.00"));
        Producto pChicha = crearProducto(e1, cBebidas, "Jarra Chicha Morada 1L", new BigDecimal("14.00"));
        crearProducto(e1, cGuarniciones, "Porcion de Papas Fritas", new BigDecimal("10.00"));

        Insumo insPollo = crearInsumo(e1, "Pollo Entero Beneficiado", "UNIDAD", new BigDecimal("10"), new BigDecimal("18.50"));
        Insumo insPapa = crearInsumo(e1, "Papa Amarilla Pre-frita", "KG", new BigDecimal("15"), new BigDecimal("4.20"));
        Insumo insInca = crearInsumo(e1, "Inca Kola 1.5L Botella", "UNIDAD", new BigDecimal("12"), new BigDecimal("6.50"));

        crearInventario(e1, l1, insPollo, new BigDecimal("45"));
        crearInventario(e1, l1, insPapa, new BigDecimal("60"));
        crearInventario(e1, l1, insInca, new BigDecimal("30"));
        crearInventario(e1, l2, insPollo, new BigDecimal("25"));
        crearInventario(e1, l2, insPapa, new BigDecimal("35"));

        crearProveedor(e1, "Avicola San Fernando", "20100154308", "999111222");
        crearProveedor(e1, "Distribuidora Papas del Centro", "20554433221", "988777666");

        crearReceta(e1, pEntero, BigDecimal.ONE, new BigDecimal("22.70"),
                Map.of(insPollo, new BigDecimal("1.000"), insPapa, new BigDecimal("1.000")));
        crearReceta(e1, pMedio, BigDecimal.ONE, new BigDecimal("11.35"),
                Map.of(insPollo, new BigDecimal("0.500"), insPapa, new BigDecimal("0.500")));
        crearReceta(e1, pCuarto, BigDecimal.ONE, new BigDecimal("5.68"),
                Map.of(insPollo, new BigDecimal("0.250"), insPapa, new BigDecimal("0.250")));
        crearReceta(e1, pInca, BigDecimal.ONE, new BigDecimal("6.50"),
                Map.of(insInca, new BigDecimal("1.000")));

        // EMPRESA 2: Segunda polleria SaaS para validar aislamiento Multi-Tenant
        Empresa e2 = new Empresa();
        e2.setRazonSocial("Polleria La Brasa Real EIRL");
        e2.setRuc("20509988771");
        e2 = empresaRepository.save(e2);

        Local e2Local = crearLocal(e2, "Sede Miraflores", "Calle Schell 310, Lima", 5);
        crearUsuario(e2, e2Local, roles.get(RolNombre.PROPIETARIO), "Maria Rojas", "dueno@brasareal.pe", "123456");
        Categoria e2Cat = crearCategoria(e2, "Brasas");
        crearProducto(e2, e2Cat, "Pollo Real Clasico", new BigDecimal("72.00"));
    }

    private Local crearLocal(Empresa e, String nombre, String dir, int mesas) {
        Local l = new Local();
        l.setEmpresa(e);
        l.setNombre(nombre);
        l.setDireccion(dir);
        l = localRepository.save(l);
        for (int i = 1; i <= mesas; i++) {
            Mesa m = new Mesa();
            m.setEmpresa(e);
            m.setLocal(l);
            m.setNumero(i);
            m.setCapacidad(4);
            m.setEstado(EstadoMesa.LIBRE);
            mesaRepository.save(m);
        }
        return l;
    }

    private void crearUsuario(Empresa e, Local l, Rol rol, String nombre, String correo, String pass) {
        Usuario u = new Usuario();
        u.setEmpresa(e);
        u.setLocal(l);
        u.setRol(rol);
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setContrasenaHash(passwordEncoder.encode(pass));
        usuarioRepository.save(u);
    }

    private Categoria crearCategoria(Empresa e, String nombre) {
        Categoria c = new Categoria();
        c.setEmpresa(e);
        c.setNombre(nombre);
        return categoriaRepository.save(c);
    }

    private Producto crearProducto(Empresa e, Categoria c, String nombre, BigDecimal precio) {
        Producto p = new Producto();
        p.setEmpresa(e);
        p.setCategoria(c);
        p.setNombre(nombre);
        p.setPrecio(precio);
        return productoRepository.save(p);
    }

    private Insumo crearInsumo(Empresa e, String nombre, String um, BigDecimal min, BigDecimal costo) {
        Insumo i = new Insumo();
        i.setEmpresa(e);
        i.setNombre(nombre);
        i.setUnidadMedida(um);
        i.setStockMinimo(min);
        i.setCostoUnitarioActual(costo);
        return insumoRepository.save(i);
    }

    private void crearInventario(Empresa e, Local l, Insumo i, BigDecimal stock) {
        Inventario inv = new Inventario();
        inv.setEmpresa(e);
        inv.setLocal(l);
        inv.setInsumo(i);
        inv.setStockActual(stock);
        inv.setStockTeorico(stock);
        inventarioRepository.save(inv);
    }

    private void crearProveedor(Empresa e, String nombre, String ruc, String tel) {
        Proveedor p = new Proveedor();
        p.setEmpresa(e);
        p.setNombre(nombre);
        p.setRuc(ruc);
        p.setTelefono(tel);
        proveedorRepository.save(p);
    }

    private void crearReceta(Empresa e, Producto prod, BigDecimal rend, BigDecimal costoTeorico, Map<Insumo, BigDecimal> items) {
        Receta r = new Receta();
        r.setEmpresa(e);
        r.setProducto(prod);
        r.setRendimiento(rend);
        r.setCostoTeorico(costoTeorico);
        for (Map.Entry<Insumo, BigDecimal> entry : items.entrySet()) {
            DetalleReceta dr = new DetalleReceta();
            dr.setReceta(r);
            dr.setInsumo(entry.getKey());
            dr.setCantidad(entry.getValue());
            r.getDetalles().add(dr);
        }
        recetaRepository.save(r);
    }
}