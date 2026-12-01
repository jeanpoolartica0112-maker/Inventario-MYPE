package pe.edu.utp.mypeinventario.controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import pe.edu.utp.mypeinventario.service.AuthService;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
@RestController @RequestMapping("/api/empleados")
public class EmpleadoController {
 private final AuthService auth;
 public EmpleadoController(AuthService auth){this.auth=auth;}
 public record Alta(String nombre,String email,String password){}
 public record Edicion(String nombre,String email,Boolean activo){}
 public record Clave(String password){}
 @SuppressWarnings("unchecked") private String tienda(HttpServletRequest r){return ((Map<String,String>)r.getSession(false).getAttribute("user")).get("comercianteId");}
 @GetMapping public List<Map<String,Object>> listar(HttpServletRequest r){return auth.employees(tienda(r));}
 @PostMapping public ResponseEntity<?> crear(@RequestBody Alta a,HttpServletRequest r){return ResponseEntity.status(201).body(auth.createEmployee(tienda(r),a.nombre(),a.email(),a.password()));}
 @PutMapping("/{id}") public Map<String,Object> editar(@PathVariable("id") String id,@RequestBody Edicion a,HttpServletRequest r){return auth.updateEmployee(tienda(r),id,a.nombre(),a.email(),a.activo());}
 @PutMapping("/{id}/password") public Map<String,String> clave(@PathVariable("id") String id,@RequestBody Clave a,HttpServletRequest r){auth.resetEmployee(tienda(r),id,a.password());return Map.of("mensaje","Contraseña actualizada");}
}

