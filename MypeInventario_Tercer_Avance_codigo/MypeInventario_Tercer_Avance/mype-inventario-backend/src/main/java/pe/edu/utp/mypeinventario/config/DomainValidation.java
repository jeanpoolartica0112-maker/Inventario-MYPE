package pe.edu.utp.mypeinventario.config;

import pe.edu.utp.mypeinventario.domain.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Reglas de validación del dominio. Cada entidad registra su propia regla,
 * de modo que validate() solo despacha y cada método de validación es corto.
 */
public final class DomainValidation {
    private static final String COMERCIANTE_ID = "comercianteId es obligatorio";
    private static final String VARIANTE_ID = "varianteId es obligatorio";
    private static final String PRODUCTO_ID = "productoId es obligatorio";
    private static final String VENTA_ID = "ventaId es obligatorio";
    private static final String NOMBRE = "nombre es obligatorio";
    private static final String CANTIDAD = "cantidad debe ser mayor a 0";
    private static final String TIPO_INVALIDO = "tipo inválido. Debe ser uno de: ";

    private static final Map<Class<?>, Consumer<Object>> RULES = new HashMap<>();

    static {
        on(Comerciante.class, DomainValidation::comerciante);
        on(AlertaReabastecimiento.class, DomainValidation::alerta);
        on(Almacen.class, DomainValidation::almacen);
        on(AtributoVariante.class, DomainValidation::atributo);
        on(Categoria.class, x -> req(x.getNombre(), NOMBRE));
        on(CodigoBarras.class, DomainValidation::codigoBarras);
        on(ComprobantePago.class, DomainValidation::comprobante);
        on(DescuentoPromocion.class, DomainValidation::descuento);
        on(DetalleVenta.class, DomainValidation::detalleVenta);
        on(EtiquetaProducto.class, DomainValidation::etiqueta);
        on(ImagenProducto.class, DomainValidation::imagen);
        on(ListaPrecio.class, DomainValidation::listaPrecio);
        on(Lote.class, DomainValidation::lote);
        on(Marca.class, x -> req(x.getNombre(), NOMBRE));
        on(MetodoPago.class, x -> req(x.getNombre(), NOMBRE));
        on(MovimientoInventario.class, DomainValidation::movimiento);
        on(Notificacion.class, DomainValidation::notificacion);
        on(ProductoItem.class, DomainValidation::producto);
        on(ProveedorMayorista.class, x -> req(x.getRazonSocial(), "razonSocial es obligatorio"));
        on(RolPermiso.class, x -> req(x.getNombre(), NOMBRE));
        on(Sucursal.class, DomainValidation::sucursal);
        on(TipoMovimiento.class, x -> req(x.getNombre(), NOMBRE));
        on(Usuario.class, DomainValidation::usuario);
        on(VarianteSKU.class, DomainValidation::variante);
    }

    private DomainValidation() {}

    private static <T> void on(Class<T> type, Consumer<T> rule) {
        RULES.put(type, o -> rule.accept(type.cast(o)));
    }

    public static void validate(Object e) {
        if (e == null) {
            return;
        }
        Consumer<Object> rule = RULES.get(e.getClass());
        if (rule != null) {
            rule.accept(e);
        }
    }

    // ---- utilidades -------------------------------------------------------

    private static void req(String v, String msg) {
        if (v == null || v.isBlank()) {
            throw new IllegalArgumentException(msg);
        }
    }

    private static void positive(Integer v, String msg) {
        if (v == null || v <= 0) {
            throw new IllegalArgumentException(msg);
        }
    }

    private static void nonNegative(BigDecimal v, String msg) {
        if (v == null || v.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(msg);
        }
    }

    private static void oneOf(String v, Set<String> allowed, String msg) {
        if (!allowed.contains(v)) {
            throw new IllegalArgumentException(msg);
        }
    }

    private static void tipo(String v, String... allowed) {
        oneOf(v, Set.of(allowed), TIPO_INVALIDO + String.join(", ", allowed));
    }

    private static Instant iso(String v) {
        return Objects.requireNonNull(Instant.parse(v));
    }

    // ---- reglas por entidad ----------------------------------------------

    private static void comerciante(Comerciante x) {
        req(x.getNombreNegocio(), "nombreNegocio es obligatorio");
        req(x.getTelefono(), "telefono es obligatorio");
        oneOf(x.getPlanSuscripcion(), Set.of("trial", "basico", "pro"),
                "Plan inválido. Debe ser uno de: trial, basico, pro");
    }

    private static void alerta(AlertaReabastecimiento x) {
        req(x.getVarianteId(), VARIANTE_ID);
        req(x.getComercianteId(), COMERCIANTE_ID);
    }

    private static void almacen(Almacen x) {
        req(x.getComercianteId(), COMERCIANTE_ID);
        req(x.getNombre(), NOMBRE);
    }

    private static void atributo(AtributoVariante x) {
        req(x.getVarianteId(), VARIANTE_ID);
        req(x.getNombre(), NOMBRE);
        req(x.getValor(), "valor es obligatorio");
    }

    private static void codigoBarras(CodigoBarras x) {
        req(x.getVarianteId(), VARIANTE_ID);
        req(x.getCodigo(), "codigo es obligatorio");
        tipo(x.getTipo(), "EAN13", "UPC", "CODE128");
    }

    private static void comprobante(ComprobantePago x) {
        req(x.getVentaId(), VENTA_ID);
        req(x.getSerie(), "serie es obligatoria");
        req(x.getNumero(), "numero es obligatorio");
        tipo(x.getTipo(), "boleta", "factura");
    }

    private static void descuento(DescuentoPromocion x) {
        req(x.getVarianteId(), VARIANTE_ID);
        BigDecimal p = x.getPorcentaje();
        if (p == null || p.compareTo(BigDecimal.ZERO) <= 0 || p.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("porcentaje debe estar entre 0 y 100");
        }
        req(x.getFechaInicio(), "fechaInicio y fechaFin son obligatorias");
        req(x.getFechaFin(), "fechaInicio y fechaFin son obligatorias");
        iso(x.getFechaInicio());
        iso(x.getFechaFin());
    }

    private static void detalleVenta(DetalleVenta x) {
        req(x.getVentaId(), VENTA_ID);
        req(x.getVarianteId(), VARIANTE_ID);
        positive(x.getCantidad(), CANTIDAD);
        nonNegative(x.getPrecioUnitario(), "precioUnitario debe ser un número válido");
    }

    private static void etiqueta(EtiquetaProducto x) {
        req(x.getProductoId(), PRODUCTO_ID);
        req(x.getTexto(), "texto es obligatorio");
    }

    private static void imagen(ImagenProducto x) {
        req(x.getProductoId(), PRODUCTO_ID);
        req(x.getUrl(), "url es obligatoria");
    }

    private static void listaPrecio(ListaPrecio x) {
        req(x.getVarianteId(), VARIANTE_ID);
        nonNegative(x.getPrecio(), "precio debe ser un número válido");
        req(x.getVigenciaDesde(), "vigenciaDesde es obligatoria");
        iso(x.getVigenciaDesde());
    }

    private static void lote(Lote x) {
        req(x.getProveedorId(), "proveedorId es obligatorio");
        positive(x.getCantidad(), CANTIDAD);
    }

    private static void movimiento(MovimientoInventario x) {
        req(x.getVarianteId(), VARIANTE_ID);
        tipo(x.getTipo(), "entrada", "salida");
        positive(x.getCantidad(), CANTIDAD);
    }

    private static void notificacion(Notificacion x) {
        req(x.getComercianteId(), COMERCIANTE_ID);
        tipo(x.getTipo(), "alerta_stock", "venta", "sistema");
        req(x.getMensaje(), "mensaje es obligatorio");
    }

    private static void producto(ProductoItem x) {
        req(x.getComercianteId(), COMERCIANTE_ID);
        req(x.getNombre(), NOMBRE);
        nonNegative(x.getPrecioBase(), "precioBase debe ser un número válido");
    }

    private static void sucursal(Sucursal x) {
        req(x.getComercianteId(), COMERCIANTE_ID);
        req(x.getNombre(), NOMBRE);
    }

    private static void usuario(Usuario x) {
        req(x.getComercianteId(), COMERCIANTE_ID);
        req(x.getNombre(), NOMBRE);
        req(x.getEmail(), "email es obligatorio");
        req(x.getPasswordHash(), "passwordHash es obligatorio");
    }

    private static void variante(VarianteSKU x) {
        req(x.getProductoId(), PRODUCTO_ID);
        req(x.getCodigoBarra(), "codigoBarra es obligatorio");
        nonNegative(x.getPrecioVenta(), "precioVenta debe ser un número válido");
        if (x.getStockActual() == null || x.getStockActual() < 0) {
            throw new IllegalArgumentException("stockActual debe ser mayor o igual a 0");
        }
        if (x.getStockMinimo() == null || x.getStockMinimo() < 0) {
            throw new IllegalArgumentException("stockMinimo debe ser mayor o igual a 0");
        }
    }
}
