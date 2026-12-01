package pe.edu.utp.mypeinventario.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.mypeinventario.domain.*;
import pe.edu.utp.mypeinventario.dto.MovimientoRequest;
import pe.edu.utp.mypeinventario.repository.Repositories;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
@Service public class GestionService {
 public static final ZoneId LIMA=ZoneId.of("America/Lima");
 public static final List<String> METODOS=List.of("efectivo","tarjeta","yape","plin");
 private final Repositories repos; private final InventarioFacade facade;
 public GestionService(Repositories r,InventarioFacade f){repos=r;facade=f;}
 private static LocalDate parseDate(String x){try{return LocalDate.parse(x);}catch(RuntimeException e){throw new IllegalArgumentException("Fecha inválida");}}
 public static String hoy(){return LocalDate.now(LIMA).toString();}
 public static String dia(String timestamp){return Instant.parse(timestamp).atZone(LIMA).toLocalDate().toString();}
 private static String text(String v,int max,boolean required){v=v==null?"":v.trim();if(v.length()>max||(required&&v.isBlank()))throw new IllegalArgumentException("Revise los campos obligatorios y su longitud");return v;}
 private static BigDecimal money(BigDecimal n){if(n==null||n.signum()<0||n.scale()>2||n.compareTo(new BigDecimal("999999999.99"))>0)throw new IllegalArgumentException("Importe inválido");return n;}
 public List<Cliente> clientes(String tienda,boolean admin){return repos.clientes.getAll().stream().filter(c->tienda.equals(c.comercianteId)&&(admin||c.activo)).toList();}
 @Transactional public Cliente cliente(String tienda,String id,Cliente req){
  var c=id==null?new Cliente():repos.clientes.getById(id);
  if(c==null||(id!=null&&!tienda.equals(c.comercianteId)))throw new IllegalArgumentException("Cliente no encontrado");
  c.comercianteId=tienda;c.nombre=text(req.nombre,120,true);c.email=text(req.email,150,false);c.telefono=text(req.telefono,40,false);c.activo=req.activo;
  return repos.clientes.add(c.id,c);
 }
 public List<Compra> compras(String tienda){return repos.compras.getAll().stream().filter(c->tienda.equals(c.comercianteId)).toList();}
 public static void verificarCaja(Repositories repos,String tienda,String fecha){
  if(repos.cierres.getAll().stream().anyMatch(c->tienda.equals(c.comercianteId)&&fecha.equals(c.fecha)&&"CERRADO".equals(c.estado)))throw new IllegalArgumentException("La caja de esta fecha está cerrada; solicite reapertura al administrador");
 }
 @Transactional public Compra comprar(Map<String,String> user,Compra req){
  String tienda=user.get("comercianteId");repos.comerciantes.lock(tienda);verificarCaja(repos,tienda,hoy());
  var proveedor=repos.proveedores.getById(req.proveedorId);if(proveedor==null)throw new IllegalArgumentException("Proveedor no encontrado");
  var v=repos.variantes.getById(req.varianteId);if(v==null)throw new IllegalArgumentException("Variante no encontrada");
  var p=repos.productos.getById(v.getProductoId());if(p==null||!tienda.equals(p.getComercianteId()))throw new IllegalArgumentException("Producto no encontrado");
  if(req.cantidad<=0||req.cantidad>1000000||req.metodoPago==null||!METODOS.contains(req.metodoPago))throw new IllegalArgumentException("Cantidad o medio de pago inválido");
  var c=new Compra();c.comercianteId=tienda;c.proveedorId=proveedor.getId();c.proveedor=proveedor.getRazonSocial();c.varianteId=v.getId();c.producto=p.getNombre();c.cantidad=req.cantidad;c.costoUnitario=money(req.costoUnitario);c.total=money(c.costoUnitario.multiply(BigDecimal.valueOf(c.cantidad)));c.metodoPago=req.metodoPago;c.usuarioId=user.get("id");c.vendedor=user.get("nombre");
  facade.registrarMovimiento(new MovimientoRequest(v.getId(),"entrada",c.cantidad,"Compra "+c.id+" — "+c.proveedor,tienda));return repos.compras.add(c.id,c);
 }
 public List<VentaPunto> ventas(String tienda,String desde,String hasta,String empleado){
  LocalDate d=parseDate(desde),h=parseDate(hasta);if(d.isAfter(h)||d.plusYears(2).isBefore(h))throw new IllegalArgumentException("Rango inválido; máximo dos años");
  return repos.ventas.getAll().stream().filter(v->tienda.equals(v.getComercianteId())).filter(v->{String x=dia(v.getFecha());return x.compareTo(desde)>=0&&x.compareTo(hasta)<=0;}).filter(v->empleado==null||empleado.isBlank()||empleado.equals(v.getUsuarioId())).sorted(Comparator.comparing(VentaPunto::getFecha).reversed()).toList();
 }
 public Map<String,Object> reporte(String tienda,String desde,String hasta,String empleado){
  var ventas=ventas(tienda,desde,hasta,empleado);var metodos=new LinkedHashMap<String,BigDecimal>();METODOS.forEach(m->metodos.put(m,BigDecimal.ZERO));var porDia=new TreeMap<String,BigDecimal>();var porEmpleado=new TreeMap<String,BigDecimal>();BigDecimal total=BigDecimal.ZERO;
  for(var v:ventas){total=total.add(v.getTotal());metodos.merge(v.getMetodoPago(),v.getTotal(),BigDecimal::add);porDia.merge(dia(v.getFecha()),v.getTotal(),BigDecimal::add);porEmpleado.merge(v.getVendedor()==null?"Sin asignar":v.getVendedor(),v.getTotal(),BigDecimal::add);}
  return Map.of("ventas",ventas,"total",total,"cantidad",ventas.size(),"porMetodo",metodos,"porDia",porDia,"porEmpleado",porEmpleado,"desde",desde,"hasta",hasta);
 }
 public List<CierreCaja> cierres(String tienda){return repos.cierres.getAll().stream().filter(c->tienda.equals(c.comercianteId)).sorted(Comparator.comparing((CierreCaja c)->c.fecha).reversed()).toList();}
 public CierreCaja resumenCaja(String tienda,String fecha,BigDecimal apertura,BigDecimal declarado){
  LocalDate d=parseDate(fecha);if(d.isAfter(LocalDate.now(LIMA)))throw new IllegalArgumentException("La fecha no puede ser futura");
  var c=new CierreCaja();c.comercianteId=tienda;c.fecha=fecha;c.apertura=money(apertura);c.declarado=money(declarado);
  var ventas=ventas(tienda,fecha,fecha,null);METODOS.forEach(m->c.porMetodo.put(m,BigDecimal.ZERO));
  for(var v:ventas)c.porMetodo.merge(v.getMetodoPago(),v.getTotal(),BigDecimal::add);
  c.totalVentas=c.porMetodo.values().stream().reduce(BigDecimal.ZERO,BigDecimal::add);c.efectivoVentas=c.porMetodo.get("efectivo");
  c.efectivoCompras=compras(tienda).stream().filter(x->"efectivo".equals(x.metodoPago)&&fecha.equals(dia(x.fecha))).map(x->x.total).reduce(BigDecimal.ZERO,BigDecimal::add);
  c.esperado=c.apertura.add(c.efectivoVentas).subtract(c.efectivoCompras);c.diferencia=c.declarado.subtract(c.esperado);return c;
 }
 @Transactional public CierreCaja cerrar(Map<String,String> user,String fecha,BigDecimal apertura,BigDecimal declarado){
  String tienda=user.get("comercianteId");repos.comerciantes.lock(tienda);verificarCaja(repos,tienda,fecha);var c=resumenCaja(tienda,fecha,apertura,declarado);c.usuarioId=user.get("id");c.vendedor=user.get("nombre");return repos.cierres.add(c.id,c);
 }
 @Transactional public CierreCaja reabrir(Map<String,String> user,String id){String tienda=user.get("comercianteId");repos.comerciantes.lock(tienda);var c=repos.cierres.getById(id);if(c==null||!tienda.equals(c.comercianteId)||!"CERRADO".equals(c.estado))throw new IllegalArgumentException("Cierre no encontrado");c.estado="REABIERTO";c.fechaReapertura=Instant.now().toString();return repos.cierres.add(id,c);}
}

