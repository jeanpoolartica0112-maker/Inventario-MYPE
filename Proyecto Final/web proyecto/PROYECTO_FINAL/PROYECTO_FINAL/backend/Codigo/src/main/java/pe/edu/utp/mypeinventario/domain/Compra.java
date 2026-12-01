package pe.edu.utp.mypeinventario.domain;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
/** Purchase transaction with stock receipt. */
public class Compra {
 public String id=UUID.randomUUID().toString(), comercianteId,proveedorId,proveedor,varianteId,producto,usuarioId,vendedor,metodoPago;
 public String fecha=Instant.now().toString();
 public int cantidad;
 public BigDecimal costoUnitario,total;
}
