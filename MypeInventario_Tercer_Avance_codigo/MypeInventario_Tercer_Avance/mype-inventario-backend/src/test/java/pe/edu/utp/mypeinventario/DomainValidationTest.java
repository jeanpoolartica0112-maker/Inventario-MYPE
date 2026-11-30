package pe.edu.utp.mypeinventario;

import org.junit.jupiter.api.Test;
import pe.edu.utp.mypeinventario.config.DomainValidation;
import pe.edu.utp.mypeinventario.domain.Categoria;
import pe.edu.utp.mypeinventario.domain.Comerciante;
import pe.edu.utp.mypeinventario.domain.DescuentoPromocion;
import pe.edu.utp.mypeinventario.domain.MovimientoInventario;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Pruebas unitarias de las reglas de validación del dominio. */
class DomainValidationTest {

    private static String error(Object entidad) {
        return assertThrows(IllegalArgumentException.class, () -> DomainValidation.validate(entidad)).getMessage();
    }

    @Test
    void entidadNulaOTipoSinReglaNoFalla() {
        assertDoesNotThrow(() -> DomainValidation.validate(null));
        assertDoesNotThrow(() -> DomainValidation.validate("sin regla"));
    }

    @Test
    void comercianteValidoSeAcepta() {
        Comerciante c = new Comerciante();
        c.setNombreNegocio("Modas Gamarra Express");
        c.setTelefono("999111222");
        assertDoesNotThrow(() -> DomainValidation.validate(c));
    }

    @Test
    void comercianteSinTelefonoSeRechaza() {
        Comerciante c = new Comerciante();
        c.setNombreNegocio("Modas Gamarra Express");
        assertEquals("telefono es obligatorio", error(c));
    }

    @Test
    void comercianteConPlanInvalidoSeRechaza() {
        Comerciante c = new Comerciante();
        c.setNombreNegocio("Modas Gamarra Express");
        c.setTelefono("999111222");
        c.setPlanSuscripcion("gratis");
        assertEquals("Plan inválido. Debe ser uno de: trial, basico, pro", error(c));
    }

    @Test
    void categoriaSinNombreSeRechaza() {
        Categoria categoria = new Categoria();
        categoria.setNombre(" ");
        assertEquals("nombre es obligatorio", error(categoria));
    }

    @Test
    void movimientoConTipoInvalidoSeRechaza() {
        MovimientoInventario m = new MovimientoInventario();
        m.setVarianteId("v1");
        m.setTipo("ajuste");
        m.setCantidad(1);
        assertEquals("tipo inválido. Debe ser uno de: entrada, salida", error(m));
    }

    @Test
    void movimientoConCantidadCeroSeRechaza() {
        MovimientoInventario m = new MovimientoInventario();
        m.setVarianteId("v1");
        m.setTipo("entrada");
        m.setCantidad(0);
        assertEquals("cantidad debe ser mayor a 0", error(m));
    }

    @Test
    void descuentoConPorcentajeFueraDeRangoSeRechaza() {
        DescuentoPromocion d = new DescuentoPromocion();
        d.setVarianteId("v1");
        d.setPorcentaje(new BigDecimal("150"));
        assertEquals("porcentaje debe estar entre 0 y 100", error(d));
    }

    @Test
    void descuentoValidoSeAcepta() {
        DescuentoPromocion d = new DescuentoPromocion();
        d.setVarianteId("v1");
        d.setPorcentaje(new BigDecimal("10"));
        d.setFechaInicio("2026-01-01T00:00:00Z");
        d.setFechaFin("2026-12-31T00:00:00Z");
        assertDoesNotThrow(() -> DomainValidation.validate(d));
    }
}
