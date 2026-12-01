package pe.edu.utp.mypeinventario.dto;
import java.util.List;
import java.math.BigDecimal;
public record VentaRequest(String comercianteId,String metodoPago,List<Item> items,BigDecimal montoRecibido,String referenciaPago,Boolean pagoConfirmado,String cliente) {
 public VentaRequest(String comercianteId,String metodoPago,List<Item> items){this(comercianteId,metodoPago,items,null,null,null,null);}
 public record Item(String varianteId,Integer cantidad) {}
}
