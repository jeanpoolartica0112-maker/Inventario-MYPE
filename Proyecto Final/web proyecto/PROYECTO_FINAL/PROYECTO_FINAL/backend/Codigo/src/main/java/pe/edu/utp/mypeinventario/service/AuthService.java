package pe.edu.utp.mypeinventario.service;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import pe.edu.utp.mypeinventario.domain.Usuario;
import pe.edu.utp.mypeinventario.repository.Repositories;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.*;
import java.util.*;
@Service public class AuthService {
 public static final String ADMIN="ADMIN", EMPLEADO="EMPLEADO";
 private final Repositories repos;
 private final String demoEmail,demoPassword;
 private final SecureRandom random=new SecureRandom();
 public AuthService(Repositories repos,@Value("${app.demo.email}") String email,@Value("${app.demo.password}") String password){this.repos=repos;demoEmail=email;demoPassword=password;}
 private static String email(String e){return e==null?"":e.trim().toLowerCase(Locale.ROOT);}
 private static byte[] hash(String password,byte[] salt){
  var spec=new PBEKeySpec(password.toCharArray(),salt,120000,256);
  try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();}
  catch(GeneralSecurityException e){throw new IllegalStateException("No se pudo verificar contraseña",e);}
  finally{spec.clearPassword();}
 }
 private String encode(String password){
  if(password==null||password.length()<8||password.length()>200)throw new IllegalArgumentException("La contraseña debe tener entre 8 y 200 caracteres");
  byte[] salt=new byte[16];random.nextBytes(salt);var b=Base64.getEncoder();
  return b.encodeToString(salt)+":"+b.encodeToString(hash(password,salt));
 }
 private static boolean verify(String password,String stored){
  if(password==null||password.length()>200||stored==null)return false;
  try{var parts=stored.split(":");var b=Base64.getDecoder();return MessageDigest.isEqual(b.decode(parts[1]),hash(password,b.decode(parts[0])));}
  catch(RuntimeException e){return false;}
 }
 private Usuario find(String correo){return repos.usuarios.getAll().stream().filter(u->email(u.getEmail()).equals(email(correo))).findFirst().orElse(null);}
 private synchronized void ensureAdmin(){
  if(find(demoEmail)!=null)return;
  var tiendas=repos.comerciantes.getAll();if(tiendas.isEmpty())throw new IllegalStateException("Falta la tienda");
  var u=new Usuario();u.setNombre("Administrador");u.setEmail(email(demoEmail));u.setComercianteId(tiendas.get(0).getId());u.setRolId(ADMIN);u.setPasswordHash(encode(demoPassword));repos.usuarios.add(u.getId(),u);
 }
 public Map<String,String> identity(String id){
  var u=repos.usuarios.getById(id);
  if(u==null||!Boolean.TRUE.equals(u.getActivo()))return null;
  var c=repos.comerciantes.getById(u.getComercianteId());if(c==null)return null;
  return Map.of("id",u.getId(),"email",u.getEmail(),"nombre",u.getNombre(),"comercianteId",u.getComercianteId(),"negocio",c.getNombreNegocio(),"rol",u.getRolId());
 }
 public Map<String,String> login(String correo,String password){
  ensureAdmin();var u=find(correo);
  if(u==null||!Boolean.TRUE.equals(u.getActivo())||!verify(password,u.getPasswordHash()))throw new IllegalArgumentException("Correo o contraseña incorrectos");
  return identity(u.getId());
 }
 private Map<String,Object> publicUser(Usuario u){
  return Map.of("id",u.getId(),"nombre",u.getNombre(),"email",u.getEmail(),"rol",u.getRolId(),"activo",Boolean.TRUE.equals(u.getActivo()));
 }
 private Usuario employee(String tienda,String id){
  var u=repos.usuarios.getById(id);
  if(u==null||!EMPLEADO.equals(u.getRolId())||!tienda.equals(u.getComercianteId()))throw new IllegalArgumentException("Empleado no encontrado");
  return u;
 }
 private String name(String n){if(n==null||n.isBlank()||n.length()>120)throw new IllegalArgumentException("Nombre obligatorio, máximo 120 caracteres");return n.trim();}
 private String checkedEmail(String e){e=email(e);if(e.length()>150||!e.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))throw new IllegalArgumentException("Correo inválido");return e;}
 public List<Map<String,Object>> employees(String tienda){return repos.usuarios.getAll().stream().filter(u->EMPLEADO.equals(u.getRolId())&&tienda.equals(u.getComercianteId())).map(this::publicUser).toList();}
 public synchronized Map<String,Object> createEmployee(String tienda,String nombre,String correo,String password){
  ensureAdmin();correo=checkedEmail(correo);if(find(correo)!=null)throw new IllegalArgumentException("El correo ya existe");
  var u=new Usuario();u.setComercianteId(tienda);u.setNombre(name(nombre));u.setEmail(correo);u.setPasswordHash(encode(password));u.setRolId(EMPLEADO);u.setActivo(true);repos.usuarios.add(u.getId(),u);return publicUser(u);
 }
 public synchronized Map<String,Object> updateEmployee(String tienda,String id,String nombre,String correo,Boolean activo){
  var u=employee(tienda,id);correo=checkedEmail(correo);var duplicate=find(correo);if(duplicate!=null&&!id.equals(duplicate.getId()))throw new IllegalArgumentException("El correo ya existe");
  u.setNombre(name(nombre));u.setEmail(correo);if(activo!=null)u.setActivo(activo);repos.usuarios.add(id,u);return publicUser(u);
 }
 public synchronized void resetEmployee(String tienda,String id,String clave){var u=employee(tienda,id);u.setPasswordHash(encode(clave));repos.usuarios.add(id,u);}
 public synchronized void changePassword(String id,String actual,String nueva){var u=repos.usuarios.getById(id);if(u==null||!verify(actual,u.getPasswordHash()))throw new IllegalArgumentException("Contraseña actual incorrecta");u.setPasswordHash(encode(nueva));repos.usuarios.add(id,u);}
}
