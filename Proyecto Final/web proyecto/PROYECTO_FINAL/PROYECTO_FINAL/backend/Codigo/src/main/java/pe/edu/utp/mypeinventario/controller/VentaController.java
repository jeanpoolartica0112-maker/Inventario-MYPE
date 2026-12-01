package pe.edu.utp.mypeinventario.controller;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.utp.mypeinventario.domain.*;
import pe.edu.utp.mypeinventario.dto.VentaRequest;
import pe.edu.utp.mypeinventario.repository.Repositories;
import pe.edu.utp.mypeinventario.service.InventarioFacade;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
@RestController @RequestMapping("/api/ventas")
public class VentaController {
 private final Repositories repos; private final InventarioFacade facade;
 public VentaController(Repositories r,InventarioFacade f){repos=r;facade=f;}
 @SuppressWarnings("unchecked") private Map<String,String> user(HttpServletRequest r){return (Map<String,String>)r.getSession(false).getAttribute("user");}
 @PostMapping public ResponseEntity<?> crear(@RequestBody VentaRequest req,HttpServletRequest r){var u=user(r);return ResponseEntity.status(201).body(facade.registrarVenta(new VentaRequest(u.get("comercianteId"),req.metodoPago(),req.items(),req.montoRecibido(),req.referenciaPago(),req.pagoConfirmado(),req.cliente()),u.get("id"),u.get("nombre")));}
 @GetMapping public List<VentaPunto> listar(HttpServletRequest r){var u=user(r);return repos.ventas.getAll().stream().filter(v->u.get("comercianteId").equals(v.getComercianteId())&&("ADMIN".equals(u.get("rol"))||u.get("id").equals(v.getUsuarioId()))).toList();}
 @GetMapping("/alertas/{comercianteId}") public List<AlertaReabastecimiento> alertas(@PathVariable String comercianteId,HttpServletRequest r){var u=user(r);return repos.alertas.getAll().stream().filter(a->u.get("comercianteId").equals(a.getComercianteId())).toList();}
}

