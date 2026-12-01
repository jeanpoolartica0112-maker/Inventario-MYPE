package pe.edu.utp.mypeinventario.web;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import com.fasterxml.jackson.databind.ObjectMapper;
/** Cliente REST del frontend. Conserva las cookies de autenticación por instancia. */
public final class RestClient {
 private static final ObjectMapper JSON=new ObjectMapper();
 private final HttpClient client=HttpClient.newBuilder().cookieHandler(new CookieManager(null,CookiePolicy.ACCEPT_ORIGINAL_SERVER)).connectTimeout(Duration.ofSeconds(5)).build();
 /** Respuesta HTTP con código de estado y cuerpo JSON decodificado. */
 public record Result(int status,Object body){}
 /** Ejecuta una solicitud al backend configurado mediante MYPE_API_URL.
  * @param method método HTTP
  * @param path ruta relativa a /api
  * @param body objeto JSON o null
  * @return código y cuerpo de la respuesta
  * @throws Exception si ocurre un error de transporte o decodificación
  */
 public Result request(String method,String path,Object body)throws Exception{
  String base=System.getenv().getOrDefault("MYPE_API_URL","http://localhost:8080/mypeinventario");
  var b=HttpRequest.newBuilder(URI.create(base+"/api"+path)).timeout(Duration.ofSeconds(10)).header("Accept","application/json").header("X-Mype-Client","web");
  b.method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body))).header("Content-Type","application/json");
  var r=client.send(b.build(),HttpResponse.BodyHandlers.ofString());
  return new Result(r.statusCode(),r.body().isBlank()?null:JSON.readValue(r.body(),Object.class));
 }
}
