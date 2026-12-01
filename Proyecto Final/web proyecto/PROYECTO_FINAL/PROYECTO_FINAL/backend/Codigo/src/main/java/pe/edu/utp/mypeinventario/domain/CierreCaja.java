package pe.edu.utp.mypeinventario.domain;
import java.time.Instant;
import java.util.*;
import java.math.BigDecimal;
/** Cash register closing snapshot in Peru local time. */
public class CierreCaja {
 public String id=UUID.randomUUID().toString(), comercianteId,fecha,usuarioId,vendedor,estado="CERRADO",fechaCierre=Instant.now().toString(),fechaReapertura;
 public BigDecimal apertura, efectivoVentas, efectivoCompras, esperado, declarado,diferencia,totalVentas;
 public Map<String,BigDecimal> porMetodo=new LinkedHashMap<>();
}
