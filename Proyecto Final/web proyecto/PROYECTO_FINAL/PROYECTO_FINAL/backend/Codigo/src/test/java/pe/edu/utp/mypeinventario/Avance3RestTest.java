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
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:avance3;DB_CLOSE_DELAY=-1","app.demo.email=avance3@demo.test","app.demo.password=DemoTest2026!"})
@AutoConfigureMockMvc
class Avance3RestTest {
 @Autowired MockMvc mvc;
 @Autowired ObjectMapper json;
 @Test void flujoCatalogoJson() throws Exception {
  var login=mvc.perform(post("/api/auth/login").header("X-Mype-Client","web").contentType("application/json")
    .content(json.writeValueAsString(Map.of("email","avance3@demo.test","password","DemoTest2026!"))))
    .andExpect(status().isOk()).andReturn();
  var session=(MockHttpSession)login.getRequest().getSession(false);
  String comercio=json.readTree(login.getResponse().getContentAsString()).get("comercianteId").asText();
  mvc.perform(post("/api/productos").session(session).header("X-Mype-Client","web").contentType("application/json")
    .content(json.writeValueAsString(Map.of("comercianteId",comercio,"nombre","Producto prueba","categoria","Ropa","precioBase",19.99))))
    .andExpect(status().isCreated()).andExpect(header().exists("Location")).andExpect(jsonPath("$.nombre").value("Producto prueba"));
  mvc.perform(get("/api/productos").session(session)).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
 }
}
