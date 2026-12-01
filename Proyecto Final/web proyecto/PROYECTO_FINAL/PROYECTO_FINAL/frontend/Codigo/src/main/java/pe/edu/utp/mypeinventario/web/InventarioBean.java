package pe.edu.utp.mypeinventario.web;


import java.io.Serializable;



import java.util.*;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

/** Session-scoped JSF view model; calls the existing authenticated REST API. */
@ManagedBean(name="inventario")
@SessionScoped
public class InventarioBean implements Serializable {
    private String correo="", clave="", nombre="", categoria="", precio="", descripcion="";
    private Map<String,Object> usuario;
    private String empleadoNombre="", empleadoCorreo="", empleadoClave="";
    private List<Map<String,Object>> empleados=new ArrayList<>();
    public boolean isAdministrador(){return usuario!=null && "ADMIN".equals(usuario.get("rol"));}
    public String getPerfil(){return isAdministrador()?"Administrador":"Empleado";}
    public List<Map<String,Object>> getEmpleados(){return empleados;}
    public String getEmpleadoNombre(){return empleadoNombre;} public void setEmpleadoNombre(String s){empleadoNombre=s;}
    public String getEmpleadoCorreo(){return empleadoCorreo;} public void setEmpleadoCorreo(String s){empleadoCorreo=s;}
    public String getEmpleadoClave(){return empleadoClave;} public void setEmpleadoClave(String s){empleadoClave=s;}
    @SuppressWarnings("unchecked") public void consultarEmpleados(){
        if(!isAdministrador())return;
        try{empleados=(List<Map<String,Object>>)call("GET","/empleados",null);}catch(Exception e){message("No se pudieron consultar las cuentas.",true);}
    }
    public void crearEmpleado(){
        if(!isAdministrador())return;
        try{call("POST","/empleados",Map.of("nombre",empleadoNombre,"email",empleadoCorreo,"password",empleadoClave));empleadoNombre=empleadoCorreo="";consultarEmpleados();message("Cuenta creada.",false);}
        catch(Exception e){message("No se pudo registrar el empleado. Verifique los datos.",true);}
        finally{empleadoClave="";}
    }
    private List<Map<String,Object>> productos=new ArrayList<>(), variantes=new ArrayList<>();
    private String skuVenta="", metodoVenta="efectivo", recibido="", referencia="", clienteVenta="";
    private int cantidadVenta=1;
    private boolean confirmado;
    private Map<String,Object> ultimaVenta;
    public String getSkuVenta(){return skuVenta;} public void setSkuVenta(String v){skuVenta=v;}
    public String getMetodoVenta(){return metodoVenta;} public void setMetodoVenta(String v){metodoVenta=v;}
    public String getRecibido(){return recibido;} public void setRecibido(String v){recibido=v;}
    public String getReferencia(){return referencia;} public void setReferencia(String v){referencia=v;}
    public String getClienteVenta(){return clienteVenta;} public void setClienteVenta(String v){clienteVenta=v;}
    public int getCantidadVenta(){return cantidadVenta;} public void setCantidadVenta(int v){cantidadVenta=v;}
    public boolean isConfirmado(){return confirmado;} public void setConfirmado(boolean v){confirmado=v;}
    public Map<String,Object> getUltimaVenta(){return ultimaVenta;}
    @SuppressWarnings("unchecked") public void vender(){
        if(!isAutenticado())return;
        try{
            Map<String,Object> body=new HashMap<>();body.put("metodoPago",metodoVenta);body.put("cliente",clienteVenta);
            body.put("items",List.of(Map.of("varianteId",skuVenta,"cantidad",cantidadVenta)));
            if("efectivo".equals(metodoVenta))body.put("montoRecibido",new java.math.BigDecimal(recibido));
            else{body.put("referenciaPago",referencia);body.put("pagoConfirmado",confirmado);}
            var result=(Map<String,Object>)call("POST","/ventas",body);
            ultimaVenta=(Map<String,Object>)result.get("venta");referencia=recibido=clienteVenta="";confirmado=false;actualizar();message("Venta registrada.",false);
        }catch(Exception e){message("No se pudo registrar la venta. Revise los datos.",true);}
    }
    private transient RestClient client;
    private Object call(String method,String path,Object body)throws Exception{
        if(client==null)client=new RestClient();
        var r=client.request(method,path,body);
        if(r.status()==401){usuario=null;productos.clear();variantes.clear();empleados.clear();ultimaVenta=null;}
        if(r.status()<200||r.status()>=300)throw new IllegalStateException("HTTP "+r.status());
        return r.body();
    }
    private void message(String text,boolean error){
        FacesContext.getCurrentInstance().addMessage(null,new FacesMessage(error?FacesMessage.SEVERITY_ERROR:FacesMessage.SEVERITY_INFO,text,null));
    }
    @SuppressWarnings("unchecked")
    public String entrar(){
        try { usuario=(Map<String,Object>)call("POST","/auth/login",Map.of("email",correo,"password",clave)); 
            actualizar(); consultarEmpleados(); return "productos?faces-redirect=true";
        } catch(Exception e){message("No se pudo iniciar sesion. Verifique sus datos y el backend.",true);return null;}
        finally {clave="";}
    }
    public String salir(){
        try {call("POST","/auth/logout",null);} catch(Exception ignored){}
        usuario=null;client=null;productos.clear();variantes.clear();empleados.clear();
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "index?faces-redirect=true";
    }
    @SuppressWarnings("unchecked")
    public void actualizar(){
        if(!isAutenticado())return;
        try {productos=(List<Map<String,Object>>)call("GET","/productos",null);variantes=(List<Map<String,Object>>)call("GET","/productos/variantes",null);}
        catch(Exception e){message("No se pudo consultar el inventario.",true);}
    }
    public void guardar(){
        if(!isAutenticado())return;
        try {
            var valor=new java.math.BigDecimal(precio);
            if(valor.signum()<0 || nombre.isBlank())throw new IllegalArgumentException();
            call("POST","/productos",Map.of("comercianteId",usuario.get("comercianteId"),"nombre",nombre.trim(),"categoria",categoria,"precioBase",valor,"descripcion",descripcion));
            nombre=categoria=precio=descripcion="";actualizar();message("Producto registrado.",false);
        } catch(Exception e){message("No se pudo guardar. Revise los campos y el backend.",true);}
    }
    public boolean isAutenticado(){return usuario!=null;}
    public List<Map<String,Object>> getProductos(){return productos;}
    public List<Map<String,Object>> getVariantes(){return variantes;}
    public String getCorreo(){return correo;} public void setCorreo(String x){correo=x;}
    public String getClave(){return clave;} public void setClave(String x){clave=x;}
    public String getNombre(){return nombre;} public void setNombre(String x){nombre=x;}
    public String getCategoria(){return categoria;} public void setCategoria(String x){categoria=x;}
    public String getPrecio(){return precio;} public void setPrecio(String x){precio=x;}
    public String getDescripcion(){return descripcion;} public void setDescripcion(String x){descripcion=x;}
}




