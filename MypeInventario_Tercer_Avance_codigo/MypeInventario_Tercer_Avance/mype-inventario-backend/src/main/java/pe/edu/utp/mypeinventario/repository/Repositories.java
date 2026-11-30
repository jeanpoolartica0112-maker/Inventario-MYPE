package pe.edu.utp.mypeinventario.repository;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;
import pe.edu.utp.mypeinventario.domain.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Crea el esquema normalizado (db/esquema_mypeinventario.sql) y expone un
 * repositorio JDBC por cada clase de dominio.
 */
@Component
public class Repositories {
    private static final String SELECT_ID = "SELECT id FROM ";

    public final JdbcRepository<Comerciante> comerciantes;
    public final JdbcRepository<Usuario> usuarios;
    public final JdbcRepository<RolPermiso> rolesPermiso;
    public final JdbcRepository<Sucursal> sucursales;
    public final JdbcRepository<Notificacion> notificaciones;
    public final JdbcRepository<ProductoItem> productos;
    public final JdbcRepository<Categoria> categorias;
    public final JdbcRepository<Marca> marcas;
    public final JdbcRepository<ImagenProducto> imagenesProducto;
    public final JdbcRepository<EtiquetaProducto> etiquetasProducto;
    public final JdbcRepository<VarianteSKU> variantes;
    public final JdbcRepository<AtributoVariante> atributosVariante;
    public final JdbcRepository<CodigoBarras> codigosBarras;
    public final JdbcRepository<ListaPrecio> listasPrecio;
    public final JdbcRepository<DescuentoPromocion> descuentosPromocion;
    public final JdbcRepository<MovimientoInventario> movimientos;
    public final JdbcRepository<AlertaReabastecimiento> alertas;
    public final JdbcRepository<Almacen> almacenes;
    public final JdbcRepository<Lote> lotes;
    public final JdbcRepository<TipoMovimiento> tiposMovimiento;
    public final JdbcRepository<VentaPunto> ventas;
    public final JdbcRepository<ProveedorMayorista> proveedores;
    public final JdbcRepository<DetalleVenta> detallesVenta;
    public final JdbcRepository<MetodoPago> metodosPago;
    public final JdbcRepository<ComprobantePago> comprobantesPago;

    public Repositories(JdbcTemplate jdbc) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.NONE);
        mapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        crearEsquema(jdbc);

        comerciantes = new JdbcRepository<>(jdbc, mapper, Comerciante.class, "comerciante",
                java.util.List.of("nombreNegocio", "rubro", "telefono", "planSuscripcion", "fechaRegistro"))
                .afterLoad((db, c) -> c.setProductos(
                        db.queryForList(SELECT_ID + "productoitem WHERE comerciante_id=? ORDER BY id", String.class, c.getId())));
        usuarios = new JdbcRepository<>(jdbc, mapper, Usuario.class, "usuario",
                java.util.List.of("comercianteId", "rolId", "nombre", "email", "passwordHash", "activo", "fechaCreacion"));
        rolesPermiso = new JdbcRepository<>(jdbc, mapper, RolPermiso.class, "rolpermiso", java.util.List.of("nombre"))
                .afterLoad((db, r) -> r.setPermisos(
                        db.queryForList("SELECT permiso FROM rolpermiso_permiso WHERE rol_id=? ORDER BY permiso", String.class, r.getId())))
                .afterSave((db, r) -> guardarPermisos(db, r));
        sucursales = new JdbcRepository<>(jdbc, mapper, Sucursal.class, "sucursal",
                java.util.List.of("comercianteId", "nombre", "direccion", "activa"));
        notificaciones = new JdbcRepository<>(jdbc, mapper, Notificacion.class, "notificacion",
                java.util.List.of("comercianteId", "tipo", "mensaje", "leida", "fechaEnvio"));
        productos = new JdbcRepository<>(jdbc, mapper, ProductoItem.class, "productoitem",
                java.util.List.of("comercianteId", "proveedorId", "nombre", "categoria", "descripcion", "precioBase"))
                .afterLoad((db, p) -> p.setVariantes(
                        db.queryForList(SELECT_ID + "variantesku WHERE producto_id=? ORDER BY id", String.class, p.getId())));
        categorias = new JdbcRepository<>(jdbc, mapper, Categoria.class, "categoria", java.util.List.of("nombre", "descripcion"));
        marcas = new JdbcRepository<>(jdbc, mapper, Marca.class, "marca", java.util.List.of("nombre"));
        imagenesProducto = new JdbcRepository<>(jdbc, mapper, ImagenProducto.class, "imagenproducto",
                java.util.List.of("productoId", "url", "esPrincipal"));
        etiquetasProducto = new JdbcRepository<>(jdbc, mapper, EtiquetaProducto.class, "etiquetaproducto",
                java.util.List.of("productoId", "texto"));
        variantes = new JdbcRepository<>(jdbc, mapper, VarianteSKU.class, "variantesku",
                java.util.List.of("productoId", "codigoBarra", "talla", "color", "stockActual", "stockMinimo", "precioVenta"));
        atributosVariante = new JdbcRepository<>(jdbc, mapper, AtributoVariante.class, "atributovariante",
                java.util.List.of("varianteId", "nombre", "valor"));
        codigosBarras = new JdbcRepository<>(jdbc, mapper, CodigoBarras.class, "codigobarras",
                java.util.List.of("varianteId", "codigo", "tipo"));
        listasPrecio = new JdbcRepository<>(jdbc, mapper, ListaPrecio.class, "listaprecio",
                java.util.List.of("varianteId", "precio", "vigenciaDesde"));
        descuentosPromocion = new JdbcRepository<>(jdbc, mapper, DescuentoPromocion.class, "descuentopromocion",
                java.util.List.of("varianteId", "porcentaje", "fechaInicio", "fechaFin"));
        movimientos = new JdbcRepository<>(jdbc, mapper, MovimientoInventario.class, "movimientoinventario",
                java.util.List.of("varianteId", "tipo", "cantidad", "motivo", "fecha"));
        alertas = new JdbcRepository<>(jdbc, mapper, AlertaReabastecimiento.class, "alertareabastecimiento",
                java.util.List.of("varianteId", "comercianteId", "mensaje", "estado", "fechaGeneracion"));
        almacenes = new JdbcRepository<>(jdbc, mapper, Almacen.class, "almacen",
                java.util.List.of("comercianteId", "nombre", "direccion"));
        lotes = new JdbcRepository<>(jdbc, mapper, Lote.class, "lote", java.util.List.of("proveedorId", "cantidad", "fechaIngreso"));
        tiposMovimiento = new JdbcRepository<>(jdbc, mapper, TipoMovimiento.class, "tipomovimiento",
                java.util.List.of("nombre", "descripcion"));
        ventas = new JdbcRepository<>(jdbc, mapper, VentaPunto.class, "ventapunto",
                java.util.List.of("comercianteId", "metodoPago", "fecha", "total"))
                .afterLoad((db, v) -> cargarDetalle(db, v));
        proveedores = new JdbcRepository<>(jdbc, mapper, ProveedorMayorista.class, "proveedormayorista",
                java.util.List.of("razonSocial", "categoriaAtendida", "contacto"));
        detallesVenta = new JdbcRepository<>(jdbc, mapper, DetalleVenta.class, "detalleventa",
                java.util.List.of("ventaId", "varianteId", "cantidad", "precioUnitario"));
        metodosPago = new JdbcRepository<>(jdbc, mapper, MetodoPago.class, "metodopago", java.util.List.of("nombre", "activo"));
        comprobantesPago = new JdbcRepository<>(jdbc, mapper, ComprobantePago.class, "comprobantepago",
                java.util.List.of("ventaId", "tipo", "serie", "numero", "fechaEmision"));
    }

    /**
     * Crea las tablas. Si la base de datos es del segundo avance (tablas con
     * columna payload JSON) se recrea completa con el esquema normalizado.
     */
    private static void crearEsquema(JdbcTemplate jdbc) {
        Integer legado = jdbc.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME='COMERCIANTE' AND COLUMN_NAME='PAYLOAD'",
                Integer.class);
        if (legado != null && legado > 0) {
            jdbc.execute("DROP ALL OBJECTS");
        }
        new ResourceDatabasePopulator(new ClassPathResource("db/esquema_mypeinventario.sql"))
                .execute(Objects.requireNonNull(jdbc.getDataSource()));
    }

    private static void guardarPermisos(JdbcTemplate db, RolPermiso rol) {
        db.update("DELETE FROM rolpermiso_permiso WHERE rol_id=?", rol.getId());
        for (String permiso : rol.getPermisos()) {
            db.update("INSERT INTO rolpermiso_permiso (rol_id,permiso) VALUES (?,?)", rol.getId(), permiso);
        }
    }

    private static void cargarDetalle(JdbcTemplate db, VentaPunto venta) {
        venta.getDetalle().clear();
        db.query("SELECT variante_id,cantidad,precio_unitario FROM detalleventa WHERE venta_id=? ORDER BY id", rs -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("varianteId", rs.getString(1));
            item.put("cantidad", rs.getInt(2));
            item.put("precioUnitario", rs.getBigDecimal(3));
            venta.getDetalle().add(item);
        }, venta.getId());
    }
}
