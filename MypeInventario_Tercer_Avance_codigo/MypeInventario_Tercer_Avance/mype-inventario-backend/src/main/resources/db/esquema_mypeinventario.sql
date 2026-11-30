-- Esquema relacional normalizado de MypeInventario (H2).
-- Una tabla por clase de dominio (25) + una tabla asociativa para el atributo
-- multivaluado RolPermiso.permisos. Sin columnas JSON: cada atributo es una columna.
-- Los valores permitidos de texto (plan, tipo, estado) los valida DomainValidation;
-- aquí solo se usan CHECK numéricos para no depender de la sesión que creó la tabla.

-- ===== Tablas independientes =====
CREATE TABLE IF NOT EXISTS comerciante (
  id VARCHAR(36) PRIMARY KEY,
  nombre_negocio VARCHAR(150) NOT NULL,
  rubro VARCHAR(100),
  telefono VARCHAR(30) NOT NULL,
  plan_suscripcion VARCHAR(20) NOT NULL,
  fecha_registro VARCHAR(40)
);
CREATE TABLE IF NOT EXISTS proveedormayorista (
  id VARCHAR(36) PRIMARY KEY,
  razon_social VARCHAR(150) NOT NULL,
  categoria_atendida VARCHAR(100),
  contacto VARCHAR(150)
);
CREATE TABLE IF NOT EXISTS rolpermiso (
  id VARCHAR(36) PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL
);
CREATE TABLE IF NOT EXISTS categoria (
  id VARCHAR(36) PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  descripcion VARCHAR(255)
);
CREATE TABLE IF NOT EXISTS marca (
  id VARCHAR(36) PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL
);
CREATE TABLE IF NOT EXISTS tipomovimiento (
  id VARCHAR(36) PRIMARY KEY,
  nombre VARCHAR(50) NOT NULL,
  descripcion VARCHAR(255)
);
CREATE TABLE IF NOT EXISTS metodopago (
  id VARCHAR(36) PRIMARY KEY,
  nombre VARCHAR(50) NOT NULL,
  activo BOOLEAN
);

-- ===== Seguridad y negocio =====
CREATE TABLE IF NOT EXISTS usuario (
  id VARCHAR(36) PRIMARY KEY,
  comerciante_id VARCHAR(36) NOT NULL REFERENCES comerciante(id),
  rol_id VARCHAR(36) REFERENCES rolpermiso(id),
  nombre VARCHAR(150) NOT NULL,
  email VARCHAR(150) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  activo BOOLEAN,
  fecha_creacion VARCHAR(40)
);
CREATE TABLE IF NOT EXISTS sucursal (
  id VARCHAR(36) PRIMARY KEY,
  comerciante_id VARCHAR(36) NOT NULL REFERENCES comerciante(id),
  nombre VARCHAR(150) NOT NULL,
  direccion VARCHAR(255),
  activa BOOLEAN
);
CREATE TABLE IF NOT EXISTS notificacion (
  id VARCHAR(36) PRIMARY KEY,
  comerciante_id VARCHAR(36) NOT NULL REFERENCES comerciante(id),
  tipo VARCHAR(30) NOT NULL,
  mensaje VARCHAR(500) NOT NULL,
  leida BOOLEAN,
  fecha_envio VARCHAR(40)
);
CREATE TABLE IF NOT EXISTS rolpermiso_permiso (
  rol_id VARCHAR(36) NOT NULL REFERENCES rolpermiso(id) ON DELETE CASCADE,
  permiso VARCHAR(100) NOT NULL,
  PRIMARY KEY (rol_id, permiso)
);

-- ===== Catálogo =====
CREATE TABLE IF NOT EXISTS productoitem (
  id VARCHAR(36) PRIMARY KEY,
  comerciante_id VARCHAR(36) NOT NULL REFERENCES comerciante(id),
  proveedor_id VARCHAR(36) REFERENCES proveedormayorista(id),
  nombre VARCHAR(150) NOT NULL,
  categoria VARCHAR(100),
  descripcion VARCHAR(500),
  precio_base DECIMAL(14,2) NOT NULL CHECK (precio_base >= 0)
);
CREATE TABLE IF NOT EXISTS imagenproducto (
  id VARCHAR(36) PRIMARY KEY,
  producto_id VARCHAR(36) NOT NULL REFERENCES productoitem(id),
  url VARCHAR(500) NOT NULL,
  es_principal BOOLEAN
);
CREATE TABLE IF NOT EXISTS etiquetaproducto (
  id VARCHAR(36) PRIMARY KEY,
  producto_id VARCHAR(36) NOT NULL REFERENCES productoitem(id),
  texto VARCHAR(100) NOT NULL
);

-- ===== Variantes y precios =====
CREATE TABLE IF NOT EXISTS variantesku (
  id VARCHAR(36) PRIMARY KEY,
  producto_id VARCHAR(36) NOT NULL REFERENCES productoitem(id),
  codigo_barra VARCHAR(100) NOT NULL UNIQUE,
  talla VARCHAR(30),
  color VARCHAR(50),
  stock_actual INTEGER NOT NULL CHECK (stock_actual >= 0),
  stock_minimo INTEGER NOT NULL CHECK (stock_minimo >= 0),
  precio_venta DECIMAL(14,2) NOT NULL CHECK (precio_venta >= 0)
);
CREATE TABLE IF NOT EXISTS atributovariante (
  id VARCHAR(36) PRIMARY KEY,
  variante_id VARCHAR(36) NOT NULL REFERENCES variantesku(id),
  nombre VARCHAR(100) NOT NULL,
  valor VARCHAR(150) NOT NULL
);
CREATE TABLE IF NOT EXISTS codigobarras (
  id VARCHAR(36) PRIMARY KEY,
  variante_id VARCHAR(36) NOT NULL REFERENCES variantesku(id),
  codigo VARCHAR(100) NOT NULL,
  tipo VARCHAR(20) NOT NULL
);
CREATE TABLE IF NOT EXISTS listaprecio (
  id VARCHAR(36) PRIMARY KEY,
  variante_id VARCHAR(36) NOT NULL REFERENCES variantesku(id),
  precio DECIMAL(14,2) NOT NULL CHECK (precio >= 0),
  vigencia_desde VARCHAR(40) NOT NULL
);
CREATE TABLE IF NOT EXISTS descuentopromocion (
  id VARCHAR(36) PRIMARY KEY,
  variante_id VARCHAR(36) NOT NULL REFERENCES variantesku(id),
  porcentaje DECIMAL(5,2) NOT NULL CHECK (porcentaje > 0 AND porcentaje <= 100),
  fecha_inicio VARCHAR(40) NOT NULL,
  fecha_fin VARCHAR(40) NOT NULL
);

-- ===== Inventario y alertas =====
CREATE TABLE IF NOT EXISTS movimientoinventario (
  id VARCHAR(36) PRIMARY KEY,
  variante_id VARCHAR(36) NOT NULL REFERENCES variantesku(id),
  tipo VARCHAR(20) NOT NULL,
  cantidad INTEGER NOT NULL CHECK (cantidad > 0),
  motivo VARCHAR(255),
  fecha VARCHAR(40)
);
CREATE TABLE IF NOT EXISTS alertareabastecimiento (
  id VARCHAR(36) PRIMARY KEY,
  variante_id VARCHAR(36) NOT NULL REFERENCES variantesku(id),
  comerciante_id VARCHAR(36) NOT NULL REFERENCES comerciante(id),
  mensaje VARCHAR(500),
  estado VARCHAR(20) NOT NULL,
  fecha_generacion VARCHAR(40)
);
CREATE TABLE IF NOT EXISTS almacen (
  id VARCHAR(36) PRIMARY KEY,
  comerciante_id VARCHAR(36) NOT NULL REFERENCES comerciante(id),
  nombre VARCHAR(150) NOT NULL,
  direccion VARCHAR(255)
);
CREATE TABLE IF NOT EXISTS lote (
  id VARCHAR(36) PRIMARY KEY,
  proveedor_id VARCHAR(36) NOT NULL REFERENCES proveedormayorista(id),
  cantidad INTEGER NOT NULL CHECK (cantidad > 0),
  fecha_ingreso VARCHAR(40)
);

-- ===== Ventas =====
CREATE TABLE IF NOT EXISTS ventapunto (
  id VARCHAR(36) PRIMARY KEY,
  comerciante_id VARCHAR(36) NOT NULL REFERENCES comerciante(id),
  metodo_pago VARCHAR(20),
  fecha VARCHAR(40),
  total DECIMAL(14,2) NOT NULL CHECK (total >= 0)
);
CREATE TABLE IF NOT EXISTS detalleventa (
  id VARCHAR(36) PRIMARY KEY,
  venta_id VARCHAR(36) NOT NULL REFERENCES ventapunto(id),
  variante_id VARCHAR(36) NOT NULL REFERENCES variantesku(id),
  cantidad INTEGER NOT NULL CHECK (cantidad > 0),
  precio_unitario DECIMAL(14,2) NOT NULL CHECK (precio_unitario >= 0)
);
CREATE TABLE IF NOT EXISTS comprobantepago (
  id VARCHAR(36) PRIMARY KEY,
  venta_id VARCHAR(36) NOT NULL REFERENCES ventapunto(id),
  tipo VARCHAR(20) NOT NULL,
  serie VARCHAR(10) NOT NULL,
  numero VARCHAR(20) NOT NULL,
  fecha_emision VARCHAR(40)
);
