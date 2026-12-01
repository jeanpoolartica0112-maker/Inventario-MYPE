package pe.edu.utp.mypeinventario.domain;
import java.util.UUID;
/** Customer contact data for a single store. */
public class Cliente {
 public String id=UUID.randomUUID().toString(), comercianteId,nombre,email="",telefono="";
 public boolean activo=true;
}
