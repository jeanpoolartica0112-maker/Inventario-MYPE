package pe.edu.utp.mypeinventario.controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import pe.edu.utp.mypeinventario.domain.*;
import pe.edu.utp.mypeinventario.service.*;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;
@RestController @RequestMapping("/api")
public class GestionController {
 private final GestionService g;
 public GestionController(GestionService g){this.g=g;}
 @SuppressWarnings("unchecked") private Map<String,String> user(HttpServletRequest r){return (Map<String,String>)r.getSession(false).getAttribute("user");}
 private String tienda(HttpServletRequest r){return user(r).get("comercianteId");}
 @GetMapping("/clientes") public List<?> clientes(HttpServletRequest r){boolean admin="ADMIN".equals(user(r).get("rol"));var clientes=g.clientes(tienda(r),admin);return admin?clientes:clientes.stream().map(c->Map.of("id",c.id,"nombre",c.nombre,"activo",true)).toList();}
 @PostMapping("/clientes") public ResponseEntity<Cliente> cliente(@RequestBody Cliente c,HttpServletRequest r){return ResponseEntity.status(201).body(g.cliente(tienda(r),null,c));}
 @PutMapping("/clientes/{id}") public Cliente editar(@PathVariable("id") String id,@RequestBody Cliente c,HttpServletRequest r){return g.cliente(tienda(r),id,c);}
 @GetMapping("/compras") public List<Compra> compras(HttpServletRequest r){return g.compras(tienda(r));}
 @PostMapping("/compras") public ResponseEntity<Compra> comprar(@RequestBody Compra c,HttpServletRequest r){return ResponseEntity.status(201).body(g.comprar(user(r),c));}
 @GetMapping("/reportes/ventas") public Map<String,Object> reporte(@RequestParam String desde,@RequestParam String hasta,@RequestParam(required=false) String empleado,HttpServletRequest r){return g.reporte(tienda(r),desde,hasta,empleado);}
 @GetMapping("/reportes/ventas.xlsx") public ResponseEntity<byte[]> xlsx(@RequestParam String desde,@RequestParam String hasta,@RequestParam(required=false) String empleado,HttpServletRequest r)throws Exception{return ResponseEntity.ok().header("Content-Disposition","attachment; filename=ventas.xlsx").contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")).body(ReportExport.xlsx(g.ventas(tienda(r),desde,hasta,empleado)));}
 @GetMapping("/reportes/ventas.pdf") public ResponseEntity<byte[]> pdf(@RequestParam String desde,@RequestParam String hasta,@RequestParam(required=false) String empleado,HttpServletRequest r)throws Exception{return ResponseEntity.ok().header("Content-Disposition","attachment; filename=ventas.pdf").contentType(MediaType.APPLICATION_PDF).body(ReportExport.pdf(g.ventas(tienda(r),desde,hasta,empleado),desde,hasta));}
 public record CierreRequest(String fecha,BigDecimal apertura,BigDecimal declarado){}
 @GetMapping("/caja") public List<CierreCaja> cierres(HttpServletRequest r){return g.cierres(tienda(r));}
 @GetMapping("/caja/resumen") public CierreCaja caja(@RequestParam String fecha,@RequestParam(defaultValue="0") BigDecimal apertura,@RequestParam(defaultValue="0") BigDecimal declarado,HttpServletRequest r){return g.resumenCaja(tienda(r),fecha,apertura,declarado);}
 @PostMapping("/caja") public ResponseEntity<CierreCaja> cierre(@RequestBody CierreRequest c,HttpServletRequest r){return ResponseEntity.status(201).body(g.cerrar(user(r),c.fecha(),c.apertura(),c.declarado()));}
 @PutMapping("/caja/{id}/reabrir") public CierreCaja reabrir(@PathVariable("id") String id,HttpServletRequest r){return g.reabrir(user(r),id);}
}

