# MypeInventario · Backend

Aplicación web de **inventario y punto de venta** para una MYPE de ropa y calzado (caso académico: Modas Gamarra Express E.I.R.L., Gamarra, Lima). Curso **Desarrollo Web Integrado** · UTP · 2026.

**Integrantes:** Verastegui Tiza, Enyelberth · Sulla Meneses, Luis Anthony · Parraga Quincho, Henry Raul · Artica Robles, Jean Pool · Arroyo Castañeda, Alfredo.

## Tecnología
Java 17 · Spring Boot 2.7.18 (WAR para Tomcat 8.5.96 o superior) · Spring MVC + JDBC · HikariCP · H2 2.4.240 · Maven · JUnit 5 · JaCoCo.

## Estructura
```
backend/
├── Codigo/                      Proyecto Maven (src/main, src/test, pom.xml)
├── basedatos/                   esquema_mypeinventario.sql (26 tablas) y DiagramaER.png
├── documentacion/javadoc/       Documentación generada con Javadoc
├── DiagramaClases.png           25 clases del dominio con relaciones y multiplicidades
├── DiagramaClases_Arquitectura.png   Controladores, Facade, servicios y repositorios
├── InformePruebaEstaticaCodigo.pdf   SonarQube
├── InformePruebaRendimiento.pdf
└── InformePruebaSeguridad.pdf
```

## Ejecución
Requisitos: JDK 17+ y Maven (o el Maven integrado de IntelliJ).

```bash
cd Codigo
mvn clean verify          # compila, ejecuta las pruebas y genera target/mypeinventario.war
```
Despliegue: copiar `target/mypeinventario.war` a la carpeta `webapps` de Tomcat y abrir `http://localhost:8080/mypeinventario/`.

Usuario de demostración (configurable con las variables `DEMO_EMAIL` y `DEMO_PASSWORD`): `admin@mype.pe` / `Mype2026!`.

La base H2 se crea en `${catalina.base}/data/mypeinventario.mv.db`. El esquema se genera automáticamente desde `src/main/resources/db/esquema_mypeinventario.sql`; si existe una base del avance anterior (tablas con columna `payload`), se recrea normalizada al iniciar.

## Base de datos
26 tablas: una por cada una de las 25 clases de dominio y la tabla asociativa `rolpermiso_permiso` (atributo multivaluado `RolPermiso.permisos`). Todos los atributos son columnas; las relaciones usan claves foráneas reales. Ver `basedatos/DiagramaER.png`.

## Pruebas
- `mvn clean verify` ejecuta las pruebas de dominio, de validación, de integración (Spring + H2) y del esquema, y genera la cobertura en `target/site/jacoco/index.html`.
- Pruebas de rendimiento y seguridad: ver `../pruebas/` (scripts Node) y los informes PDF.
- Análisis estático: SonarQube (informe PDF incluido).

## Alcance y limitaciones
Una tienda y un administrador de demostración. No incluye facturación electrónica SUNAT, pagos externos ni modo offline; la autorización por usuario y rol queda como trabajo futuro.
