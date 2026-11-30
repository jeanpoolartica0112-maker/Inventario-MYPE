package pe.edu.utp.mypeinventario;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import pe.edu.utp.mypeinventario.domain.Comerciante;
import pe.edu.utp.mypeinventario.domain.ProductoItem;
import pe.edu.utp.mypeinventario.domain.RolPermiso;
import pe.edu.utp.mypeinventario.domain.Usuario;
import pe.edu.utp.mypeinventario.domain.VarianteSKU;
import pe.edu.utp.mypeinventario.dto.VentaRequest;
import pe.edu.utp.mypeinventario.repository.Repositories;
import pe.edu.utp.mypeinventario.service.InventarioFacade;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Pruebas del esquema relacional normalizado (tercer avance). */
@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:avance3test;DB_CLOSE_DELAY=-1"})
class Avance3EsquemaTest {
    @Autowired Repositories repos;
    @Autowired InventarioFacade facade;
    @Autowired JdbcTemplate jdbc;

    private Comerciante nuevoComerciante() {
        Comerciante c = new Comerciante();
        c.setNombreNegocio("Tienda de prueba");
        c.setTelefono("999111222");
        repos.comerciantes.add(c.getId(), c);
        return c;
    }

    @Test
    void existeUnaTablaPorClaseMasLaAsociativaDePermisos() {
        Integer tablas = jdbc.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA='PUBLIC'", Integer.class);
        assertEquals(26, tablas);
    }

    @Test
    void ningunaTablaConservaColumnaPayload() {
        Integer payload = jdbc.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='PUBLIC' AND COLUMN_NAME='PAYLOAD'",
                Integer.class);
        assertEquals(0, payload);
    }

    @Test
    void productoConTiendaInexistenteSeRechazaPorClaveForanea() {
        ProductoItem p = new ProductoItem();
        p.setComercianteId("no-existe");
        p.setNombre("Polo");
        p.setPrecioBase(BigDecimal.TEN);
        assertThrows(DataIntegrityViolationException.class, () -> repos.productos.add(p.getId(), p));
    }

    @Test
    void usuarioConRolInexistenteSeRechazaPorClaveForanea() {
        Comerciante c = nuevoComerciante();
        Usuario u = new Usuario();
        u.setComercianteId(c.getId());
        u.setNombre("Ana");
        u.setEmail("ana@tienda.pe");
        u.setPasswordHash("hash");
        u.setRolId("rol-inexistente");
        assertThrows(DataIntegrityViolationException.class, () -> repos.usuarios.add(u.getId(), u));
    }

    @Test
    void rolConservaSusPermisosEnLaTablaAsociativa() {
        RolPermiso rol = new RolPermiso("administrador", new ArrayList<>(List.of("ventas", "inventario")));
        repos.rolesPermiso.add(rol.getId(), rol);
        assertEquals(List.of("inventario", "ventas"), repos.rolesPermiso.getById(rol.getId()).getPermisos());
    }

    @Test
    void ventaLeidaDesdeBaseConservaSuDetalle() {
        Comerciante c = nuevoComerciante();
        ProductoItem p = new ProductoItem();
        p.setComercianteId(c.getId());
        p.setNombre("Polo");
        p.setPrecioBase(new BigDecimal("39.90"));
        facade.crearProducto(p);
        VarianteSKU sku = facade.agregarVariante(p.getId(),
                new VarianteSKU(p.getId(), "ESQ-001", "M", "Azul", 10, 2, new BigDecimal("39.90")));
        var resultado = facade.registrarVenta(new VentaRequest(c.getId(), "yape",
                List.of(new VentaRequest.Item(sku.getId(), 3))));
        var venta = (pe.edu.utp.mypeinventario.domain.VentaPunto) resultado.get("venta");
        var leida = repos.ventas.getById(venta.getId());
        assertEquals(1, leida.getDetalle().size());
        assertEquals(0, leida.getTotal().compareTo(new BigDecimal("119.70")));
        assertEquals(List.of(sku.getId()), repos.productos.getById(p.getId()).getVariantes());
    }
}
