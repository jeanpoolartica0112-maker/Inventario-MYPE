package pe.edu.utp.mypeinventario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:empleados-test;DB_CLOSE_DELAY=-1","app.demo.email=admin@demo.test","app.demo.password=Demo2026!"})
@AutoConfigureMockMvc
class EmpleadosIntegrationTest {
 @Autowired MockMvc mvc; @Autowired ObjectMapper json;
 private MockHttpSession login(String email,String password,String role)throws Exception{
  var r=mvc.perform(post("/api/auth/login").header("X-Mype-Client","web").contentType("application/json").content(json.writeValueAsString(Map.of("email",email,"password",password))))
    .andExpect(status().isOk()).andExpect(jsonPath("$.rol").value(role)).andReturn();
  return (MockHttpSession)r.getRequest().getSession(false);
 }
 @Test void administradorCreaEmpleadoYEmpleadoIniciaSesion()throws Exception{
  var admin=login("admin@demo.test","Demo2026!","ADMIN");
  var alta=mvc.perform(post("/api/empleados").session(admin).header("X-Mype-Client","web").contentType("application/json").content(json.writeValueAsString(Map.of("nombre","Empleado prueba","email","empleado@demo.test","password","Prueba2026!"))))
    .andExpect(status().isCreated()).andExpect(jsonPath("$.rol").value("EMPLEADO")).andExpect(jsonPath("$.passwordHash").doesNotExist()).andReturn();
  var empleado=login("empleado@demo.test","Prueba2026!","EMPLEADO");
  mvc.perform(get("/api/productos").session(empleado)).andExpect(status().isOk());
  mvc.perform(get("/api/empleados").session(admin)).andExpect(status().isOk()).andExpect(jsonPath("$[0].email").value("empleado@demo.test"));
 }
}
