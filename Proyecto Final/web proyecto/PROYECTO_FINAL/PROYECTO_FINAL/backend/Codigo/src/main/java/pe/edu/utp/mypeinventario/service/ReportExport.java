package pe.edu.utp.mypeinventario.service;
import pe.edu.utp.mypeinventario.domain.VentaPunto;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;
/** Exports filtered sales as a standard OOXML workbook or paginated PDF. */
public final class ReportExport {
 private ReportExport(){}
 private static String xml(String x){return x==null?"":x.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]","");}
 private static List<String> row(VentaPunto v){return List.of(GestionService.dia(v.getFecha()),Objects.toString(v.getNumeroComprobante(),v.getId()),Objects.toString(v.getVendedor(),"Sin asignar"),Objects.toString(v.getCliente(),"Cliente general"),v.getMetodoPago(),v.getTotal().toPlainString());}
 private static final List<String> HEADER=List.of("Fecha","Comprobante","Vendedor","Cliente","Metodo","Total (PEN)");
 private static void put(ZipOutputStream z,String name,String data)throws IOException{z.putNextEntry(new ZipEntry(name));z.write(data.getBytes(StandardCharsets.UTF_8));z.closeEntry();}
 public static byte[] xlsx(List<VentaPunto> ventas)throws IOException{
  var out=new ByteArrayOutputStream();
  try(var z=new ZipOutputStream(out)){
   put(z,"[Content_Types].xml","<?xml version=\"1.0\" encoding=\"UTF-8\"?><Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\"><Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/><Default Extension=\"xml\" ContentType=\"application/xml\"/><Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/><Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/></Types>");
   put(z,"_rels/.rels","<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/></Relationships>");
   put(z,"xl/workbook.xml","<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets><sheet name=\"Ventas\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>");
   put(z,"xl/_rels/workbook.xml.rels","<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/></Relationships>");
   var b=new StringBuilder("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><cols><col min=\"1\" max=\"1\" width=\"14\" customWidth=\"1\"/><col min=\"2\" max=\"2\" width=\"44\" customWidth=\"1\"/><col min=\"3\" max=\"5\" width=\"23\" customWidth=\"1\"/><col min=\"6\" max=\"6\" width=\"16\" customWidth=\"1\"/></cols><sheetData>");
   List<List<String>> rows=new ArrayList<>();rows.add(HEADER);ventas.forEach(v->rows.add(row(v)));int r=1;
   for(var cells:rows){b.append("<row r=\"").append(r).append("\">");for(int j=0;j<cells.size();j++){String ref=""+(char)('A'+j)+r;if(r>1&&j==5)b.append("<c r=\"").append(ref).append("\"><v>").append(cells.get(j)).append("</v></c>");else b.append("<c r=\"").append(ref).append("\" t=\"inlineStr\"><is><t>").append(xml(cells.get(j))).append("</t></is></c>");}b.append("</row>");r++;}
   b.append("<row r=\"").append(r).append("\"><c r=\"E").append(r).append("\" t=\"inlineStr\"><is><t>TOTAL</t></is></c><c r=\"F").append(r).append("\"><v>").append(ventas.stream().map(VentaPunto::getTotal).reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add)).append("</v></c></row>");
   put(z,"xl/worksheets/sheet1.xml",b.append("</sheetData></worksheet>").toString());
  }return out.toByteArray();
 }
 private static String safe(String s){return s.replaceAll("[\\p{Cntrl}]"," ").replace("\\","\\\\").replace("(","\\(").replace(")","\\)");}
 private static String truncate(String s,int n){return s.length()<=n?s:s.substring(0,n-1)+"~";}
 private static void line(StringBuilder b,int x,int y,int font,String s){b.append("BT /F1 ").append(font).append(" Tf ").append(x).append(" ").append(y).append(" Td (").append(safe(s)).append(") Tj ET\n");}
 private static byte[] bytes(String s){return s.getBytes(StandardCharsets.ISO_8859_1);}
 public static byte[] pdf(List<VentaPunto> ventas,String desde,String hasta)throws IOException{
  int pages=Math.max(1,(ventas.size()+24)/25);List<byte[]> objects=new ArrayList<>();
  objects.add(bytes("<< /Type /Catalog /Pages 2 0 R >>"));StringBuilder kids=new StringBuilder();for(int p=0;p<pages;p++)kids.append(4+2*p).append(" 0 R ");objects.add(bytes("<< /Type /Pages /Count "+pages+" /Kids ["+kids+"] >>"));objects.add(bytes("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>"));
  String total=ventas.stream().map(VentaPunto::getTotal).reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add).toPlainString();
  for(int p=0;p<pages;p++){
   int content=5+2*p;objects.add(bytes("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 842 595] /Resources << /Font << /F1 3 0 R >> >> /Contents "+content+" 0 R >>"));
   StringBuilder b=new StringBuilder("0.12 0.25 0.22 rg\n");line(b,32,560,20,"MypeInventario | Reporte de ventas");line(b,32,540,11,desde+" a "+hasta+" | Total: S/ "+total+" | Operaciones: "+ventas.size());b.append("0.86 0.92 0.88 rg 30 506 782 21 re f\n0.12 0.25 0.22 rg\n");int[] xs={35,105,335,470,610,710};for(int j=0;j<6;j++)line(b,xs[j],513,10,HEADER.get(j));
   for(int i=p*25;i<Math.min(ventas.size(),(p+1)*25);i++){var row=row(ventas.get(i));int y=490-(i%25)*17;int[] limits={10,38,23,23,15,14};for(int j=0;j<6;j++)line(b,xs[j],y,9,truncate(row.get(j),limits[j]));}
   line(b,35,32,9,"Reporte interno | Pagina "+(p+1)+" de "+pages);byte[] stream=bytes(b.toString());var o=new ByteArrayOutputStream();o.write(bytes("<< /Length "+stream.length+" >>\nstream\n"));o.write(stream);o.write(bytes("endstream"));objects.add(o.toByteArray());
  }
  var out=new ByteArrayOutputStream();out.write(bytes("%PDF-1.4\n"));List<Integer> offsets=new ArrayList<>();for(int i=0;i<objects.size();i++){offsets.add(out.size());out.write(bytes((i+1)+" 0 obj\n"));out.write(objects.get(i));out.write(bytes("\nendobj\n"));}int start=out.size();out.write(bytes("xref\n0 "+(objects.size()+1)+"\n0000000000 65535 f \n"));for(var n:offsets)out.write(bytes(String.format(Locale.ROOT,"%010d 00000 n \n",n)));out.write(bytes("trailer\n<< /Size "+(objects.size()+1)+" /Root 1 0 R >>\nstartxref\n"+start+"\n%%EOF\n"));return out.toByteArray();
 }
}
