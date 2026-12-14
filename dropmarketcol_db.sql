CREATE DATABASE IF NOT EXISTS dropmarketcol_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE dropmarketcol_db;

CREATE TABLE rol (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE,
    descripcion VARCHAR(150)
) ENGINE=InnoDB;

CREATE TABLE sede (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    ciudad VARCHAR(80) NOT NULL,
    direccion VARCHAR(180),
    telefono VARCHAR(20),
    estado BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE usuario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    estado ENUM('PENDIENTE','ACTIVO','INACTIVO')
        NOT NULL DEFAULT 'PENDIENTE',
    rol_id BIGINT NOT NULL,
    sede_id BIGINT NULL,
    aprobado_por BIGINT NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_aprobacion DATETIME NULL,

    CONSTRAINT fk_usuario_rol
        FOREIGN KEY (rol_id) REFERENCES rol(id),

    CONSTRAINT fk_usuario_sede
        FOREIGN KEY (sede_id) REFERENCES sede(id),

    CONSTRAINT fk_usuario_aprobador
        FOREIGN KEY (aprobado_por) REFERENCES usuario(id)
) ENGINE=InnoDB;

CREATE TABLE bodega (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    ciudad VARCHAR(80) NOT NULL,
    direccion VARCHAR(180),
    capacidad DECIMAL(12,2),
    encargado_id BIGINT NULL,
    sede_id BIGINT NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_bodega_encargado
        FOREIGN KEY (encargado_id) REFERENCES usuario(id),

    CONSTRAINT fk_bodega_sede
        FOREIGN KEY (sede_id) REFERENCES sede(id),

    CONSTRAINT chk_bodega_capacidad
        CHECK (capacidad IS NULL OR capacidad >= 0)
) ENGINE=InnoDB;

-- =========================================================
-- 2. PRODUCTOS Y PROVEEDORES
-- =========================================================

CREATE TABLE categoria_producto (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL UNIQUE,
    descripcion VARCHAR(200),
    estado BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE producto (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    descripcion TEXT,
    sku VARCHAR(50) NOT NULL UNIQUE,
    categoria_id BIGINT NOT NULL,
    precio_venta DECIMAL(12,2) NOT NULL,
    modalidad ENUM('PROPIO','DROPSHIPPING','HIBRIDO')
        NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_producto_categoria
        FOREIGN KEY (categoria_id)
        REFERENCES categoria_producto(id),

    CONSTRAINT chk_producto_precio
        CHECK (precio_venta >= 0),

    INDEX idx_producto_nombre (nombre),
    INDEX idx_producto_modalidad (modalidad)
) ENGINE=InnoDB;

CREATE TABLE proveedor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    razon_social VARCHAR(150) NOT NULL,
    nit VARCHAR(30) NOT NULL UNIQUE,
    contacto VARCHAR(100),
    correo VARCHAR(120),
    telefono VARCHAR(25),
    direccion VARCHAR(180),
    ciudad VARCHAR(80),
    estado BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE producto_proveedor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    producto_id BIGINT NOT NULL,
    proveedor_id BIGINT NOT NULL,
    sku_proveedor VARCHAR(60),
    costo_compra DECIMAL(12,2) NOT NULL,
    stock_informado INT NOT NULL DEFAULT 0,
    fecha_actualizacion_stock DATETIME NULL,
    tiempo_entrega_dias INT,
    estado BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_pp_producto
        FOREIGN KEY (producto_id) REFERENCES producto(id),

    CONSTRAINT fk_pp_proveedor
        FOREIGN KEY (proveedor_id) REFERENCES proveedor(id),

    CONSTRAINT uq_producto_proveedor
        UNIQUE (producto_id, proveedor_id),

    CONSTRAINT chk_pp_costo
        CHECK (costo_compra >= 0),

    CONSTRAINT chk_pp_stock
        CHECK (stock_informado >= 0),

    CONSTRAINT chk_pp_entrega
        CHECK (tiempo_entrega_dias IS NULL OR tiempo_entrega_dias >= 0)
) ENGINE=InnoDB;

CREATE TABLE historial_stock_proveedor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    producto_proveedor_id BIGINT NOT NULL,
    stock_reportado INT NOT NULL,
    fecha_reporte DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observacion VARCHAR(200),

    CONSTRAINT fk_historial_producto_proveedor
        FOREIGN KEY (producto_proveedor_id)
        REFERENCES producto_proveedor(id),

    CONSTRAINT chk_historial_stock
        CHECK (stock_reportado >= 0),

    INDEX idx_historial_fecha (fecha_reporte)
) ENGINE=InnoDB;

-- =========================================================
-- 3. INVENTARIO
-- =========================================================

CREATE TABLE inventario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    producto_id BIGINT NOT NULL,
    bodega_id BIGINT NOT NULL,
    stock_actual INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 0,
    stock_reservado INT NOT NULL DEFAULT 0,

    CONSTRAINT fk_inventario_producto
        FOREIGN KEY (producto_id) REFERENCES producto(id),

    CONSTRAINT fk_inventario_bodega
        FOREIGN KEY (bodega_id) REFERENCES bodega(id),

    CONSTRAINT uq_inventario_producto_bodega
        UNIQUE (producto_id, bodega_id),

    CONSTRAINT chk_inventario_stock
        CHECK (stock_actual >= 0 AND stock_minimo >= 0
               AND stock_reservado >= 0
               AND stock_reservado <= stock_actual)
) ENGINE=InnoDB;

-- =========================================================
-- 4. CLIENTES Y PEDIDOS
-- =========================================================

CREATE TABLE cliente (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    correo VARCHAR(120),
    telefono VARCHAR(25),
    direccion VARCHAR(180),
    ciudad VARCHAR(80),
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_cliente_correo (correo),
    INDEX idx_cliente_nombre (nombre)
) ENGINE=InnoDB;

CREATE TABLE pedido (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero_pedido VARCHAR(30) NOT NULL UNIQUE,
    cliente_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    fecha_pedido DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado ENUM(
        'PENDIENTE',
        'CONFIRMADO',
        'EN_PROCESO',
        'DESPACHADO',
        'ENTREGADO',
        'CANCELADO'
    ) NOT NULL DEFAULT 'PENDIENTE',
    direccion_entrega VARCHAR(180) NOT NULL,
    ciudad_entrega VARCHAR(80) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL DEFAULT 0,
    costo_envio DECIMAL(12,2) NOT NULL DEFAULT 0,
    total DECIMAL(12,2) NOT NULL DEFAULT 0,

    CONSTRAINT fk_pedido_cliente
        FOREIGN KEY (cliente_id) REFERENCES cliente(id),

    CONSTRAINT fk_pedido_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuario(id),

    CONSTRAINT chk_pedido_valores
        CHECK (subtotal >= 0 AND costo_envio >= 0 AND total >= 0),

    INDEX idx_pedido_fecha (fecha_pedido),
    INDEX idx_pedido_estado (estado)
) ENGINE=InnoDB;

CREATE TABLE detalle_pedido (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(12,2) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    modalidad_despacho ENUM('PROPIO','PROVEEDOR','MIXTO')
        NOT NULL,

    CONSTRAINT fk_detalle_pedido
        FOREIGN KEY (pedido_id) REFERENCES pedido(id),

    CONSTRAINT fk_detalle_producto
        FOREIGN KEY (producto_id) REFERENCES producto(id),

    CONSTRAINT chk_detalle_cantidad
        CHECK (cantidad > 0),

    CONSTRAINT chk_detalle_valores
        CHECK (precio_unitario >= 0 AND subtotal >= 0),

    INDEX idx_detalle_pedido (pedido_id)
) ENGINE=InnoDB;

-- =========================================================
-- 5. MOVIMIENTOS DE INVENTARIO
-- =========================================================

CREATE TABLE movimiento (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    producto_id BIGINT NOT NULL,
    bodega_origen_id BIGINT NULL,
    bodega_destino_id BIGINT NULL,
    usuario_id BIGINT NOT NULL,
    detalle_pedido_id BIGINT NULL,
    tipo ENUM('ENTRADA','SALIDA','TRASLADO') NOT NULL,
    cantidad INT NOT NULL,
    observacion VARCHAR(250),
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_mov_producto
        FOREIGN KEY (producto_id) REFERENCES producto(id),

    CONSTRAINT fk_mov_bodega_origen
        FOREIGN KEY (bodega_origen_id) REFERENCES bodega(id),

    CONSTRAINT fk_mov_bodega_destino
        FOREIGN KEY (bodega_destino_id) REFERENCES bodega(id),

    CONSTRAINT fk_mov_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuario(id),

    CONSTRAINT fk_mov_detalle_pedido
        FOREIGN KEY (detalle_pedido_id) REFERENCES detalle_pedido(id),

    CONSTRAINT chk_mov_cantidad
        CHECK (cantidad > 0),

    CONSTRAINT chk_mov_bodegas
        CHECK (
            (tipo = 'ENTRADA'
                AND bodega_origen_id IS NULL
                AND bodega_destino_id IS NOT NULL)
            OR
            (tipo = 'SALIDA'
                AND bodega_origen_id IS NOT NULL
                AND bodega_destino_id IS NULL)
            OR
            (tipo = 'TRASLADO'
                AND bodega_origen_id IS NOT NULL
                AND bodega_destino_id IS NOT NULL
                AND bodega_origen_id <> bodega_destino_id)
        ),

    INDEX idx_mov_fecha (fecha),
    INDEX idx_mov_tipo (tipo)
) ENGINE=InnoDB;

-- =========================================================
-- 6. DESPACHOS
-- =========================================================

CREATE TABLE despacho (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tipo_despacho ENUM('PROPIO','PROVEEDOR') NOT NULL,
    bodega_id BIGINT NULL,
    proveedor_id BIGINT NULL,
    transportadora VARCHAR(80),
    numero_guia VARCHAR(80),
    estado ENUM(
        'PENDIENTE',
        'SOLICITADO',
        'PREPARANDO',
        'DESPACHADO',
        'ENTREGADO',
        'CANCELADO'
    ) NOT NULL DEFAULT 'PENDIENTE',
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_despacho DATETIME NULL,
    fecha_entrega DATETIME NULL,

    CONSTRAINT fk_despacho_bodega
        FOREIGN KEY (bodega_id) REFERENCES bodega(id),

    CONSTRAINT fk_despacho_proveedor
        FOREIGN KEY (proveedor_id) REFERENCES proveedor(id),

    CONSTRAINT chk_despacho_origen
        CHECK (
            (tipo_despacho = 'PROPIO'
                AND bodega_id IS NOT NULL
                AND proveedor_id IS NULL)
            OR
            (tipo_despacho = 'PROVEEDOR'
                AND proveedor_id IS NOT NULL
                AND bodega_id IS NULL)
        ),

    INDEX idx_despacho_estado (estado),
    INDEX idx_despacho_guia (numero_guia)
) ENGINE=InnoDB;

CREATE TABLE despacho_detalle (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    despacho_id BIGINT NOT NULL,
    detalle_pedido_id BIGINT NOT NULL,
    producto_proveedor_id BIGINT NULL,
    cantidad INT NOT NULL,

    CONSTRAINT fk_dd_despacho
        FOREIGN KEY (despacho_id) REFERENCES despacho(id),

    CONSTRAINT fk_dd_detalle_pedido
        FOREIGN KEY (detalle_pedido_id) REFERENCES detalle_pedido(id),

    CONSTRAINT fk_dd_producto_proveedor
        FOREIGN KEY (producto_proveedor_id)
        REFERENCES producto_proveedor(id),

    CONSTRAINT chk_dd_cantidad
        CHECK (cantidad > 0),

    INDEX idx_dd_detalle_pedido (detalle_pedido_id)
) ENGINE=InnoDB;

-- =========================================================
-- 7. PAGOS
-- =========================================================

CREATE TABLE pago (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id BIGINT NOT NULL,
    metodo_pago ENUM(
        'EFECTIVO',
        'TRANSFERENCIA',
        'CONSIGNACION',
        'TARJETA',
        'OTRO'
    ) NOT NULL,
    valor DECIMAL(12,2) NOT NULL,
    fecha_pago DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado ENUM(
        'PENDIENTE',
        'APROBADO',
        'RECHAZADO',
        'REEMBOLSADO'
    ) NOT NULL DEFAULT 'PENDIENTE',
    referencia_transaccion VARCHAR(100),
    observacion VARCHAR(250),

    CONSTRAINT fk_pago_pedido
        FOREIGN KEY (pedido_id) REFERENCES pedido(id),

    CONSTRAINT chk_pago_valor
        CHECK (valor > 0),

    INDEX idx_pago_fecha (fecha_pago),
    INDEX idx_pago_estado (estado)
) ENGINE=InnoDB;

-- =========================================================
-- 8. AUDITORIA
-- =========================================================

CREATE TABLE auditoria (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NULL,
    modulo VARCHAR(60) NOT NULL,
    accion VARCHAR(60) NOT NULL,
    descripcion TEXT,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ip_origen VARCHAR(50),

    CONSTRAINT fk_auditoria_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuario(id)
        ON DELETE SET NULL,

    INDEX idx_auditoria_fecha (fecha),
    INDEX idx_auditoria_modulo (modulo)
) ENGINE=InnoDB;

-- =========================================================
-- 9. DATOS INICIALES
-- =========================================================

INSERT INTO rol (nombre, descripcion) VALUES
('ADMIN', 'Administrador general del sistema'),
('EMPLEADO', 'Empleado de una sede de DropMarketCol');

INSERT INTO categoria_producto (nombre, descripcion) VALUES
('Tecnologia', 'Productos tecnológicos y electrónicos'),
('Hogar', 'Artículos para el hogar'),
('Moda', 'Ropa, accesorios y complementos'),
('Belleza', 'Productos de belleza y cuidado personal'),
('Deportes', 'Artículos deportivos'),
('Otros', 'Productos de otras categorías');

-- =========================================================
-- FIN DEL SCRIPT
-- =========================================================

SELECT 'Base de datos DropMarketCol creada correctamente'
AS resultado;

USE dropmarketcol_db;

DESCRIBE usuario;

SELECT * FROM rol;

SELECT id, nombre, ciudad, estado
FROM sede;

INSERT INTO sede (nombre, ciudad, direccion, telefono, estado)
VALUES (
    'Sede Principal',
    'Bogotá',
    'Dirección principal',
    '3001234567',
    TRUE
);

SELECT
    id,
    nombre,
    correo,
    password,
    estado,
    rol_id,
    sede_id,
    fecha_creacion
FROM usuario;

SHOW COLUMNS FROM usuario LIKE 'estado';

ALTER TABLE usuario
MODIFY COLUMN estado
ENUM('PENDIENTE', 'ACTIVO', 'INACTIVO', 'RECHAZADO')
NOT NULL DEFAULT 'PENDIENTE';

SHOW TABLES;

SELECT COUNT(*) AS total_tablas
FROM information_schema.tables
WHERE table_schema = 'dropmarketcol_db'
AND table_type = 'BASE TABLE';

SELECT * FROM rol;
SELECT * FROM categoria_producto;

USE dropmarketcol_db;

SELECT
    TABLE_NAME,
    COLUMN_NAME,
    CONSTRAINT_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'dropmarketcol_db'
AND REFERENCED_TABLE_NAME IS NOT NULL
ORDER BY TABLE_NAME, COLUMN_NAME;

SELECT COUNT(*) AS total_claves_foraneas
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'dropmarketcol_db'
AND REFERENCED_TABLE_NAME IS NOT NULL;

SHOW TABLES;

SELECT
    id,
    nombre,
    correo,
    estado,
    rol_id,
    sede_id
FROM usuario;

SELECT
    id,
    nombre,
    correo,
    estado,
    rol_id,
    sede_id,
    password
FROM usuario
WHERE correo = 'sergioandrespinto@hotmail.com';

SELECT
    correo,
    LEFT(password, 4) AS inicio_hash,
    LENGTH(password) AS longitud_hash,
    estado,
    rol_id
FROM usuario
WHERE correo = 'sergioandrespinto@hotmail.com';

SELECT id, nombre, correo, estado
FROM usuario
WHERE correo = 'empleado.prueba@dropmarketcol.com';

UPDATE usuario
SET password = '$2a$10$tGvG7sD48pqf.ZQbxDjoFevAmqm3KIj5Dz/6mBlgSTpg/W32jT21q'
WHERE correo = 'empleado.prueba@dropmarketcol.com'
AND estado = 'ACTIVO';

SELECT id, correo, estado
FROM usuario
WHERE correo = 'empleado.prueba@dropmarketcol.com';

SELECT
    id,
    correo,
    estado,
    LENGTH(password) AS longitud_hash
FROM usuario
WHERE correo = 'empleado.prueba@dropmarketcol.com';

SELECT
    u.id,
    u.nombre,
    u.correo,
    u.estado,
    r.nombre AS rol
FROM usuario u
INNER JOIN rol r ON u.rol_id = r.id
WHERE u.correo = 'sergioandrespinto@hotmail.com';

USE dropmarketcol_db;

SELECT id, correo, estado
FROM usuario
WHERE correo = 'empleado.prueba@dropmarketcol.com';

ALTER TABLE movimiento
ADD COLUMN clave_solicitud VARCHAR(100) NULL;

CREATE UNIQUE INDEX uq_movimiento_clave_solicitud
ON movimiento (clave_solicitud);

ALTER TABLE movimiento
ADD COLUMN clave_solicitud VARCHAR(100) NULL;

CREATE UNIQUE INDEX uq_movimiento_clave_solicitud
ON movimiento (clave_solicitud);

SHOW COLUMNS FROM movimiento LIKE 'clave_solicitud';

SHOW INDEX FROM movimiento
WHERE Key_name = 'uq_movimiento_clave_solicitud';

DESCRIBE pedido;
DESCRIBE detalle_pedido;

DESCRIBE detalle_pedido;
SHOW CREATE TABLE pedido;

SELECT
    COLUMN_NAME,
    COLUMN_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'dropmarketcol_db'
AND TABLE_NAME = 'pedido';

SELECT
    TABLE_NAME,
    COLUMN_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'dropmarketcol_db'
AND TABLE_NAME IN ('pedido', 'detalle_pedido')
AND REFERENCED_TABLE_NAME IS NOT NULL;

SHOW COLUMNS FROM pedido LIKE 'estado';

SHOW CREATE TABLE pedido;

CREATE TABLE abastecimiento_pedido (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    detalle_pedido_id BIGINT NOT NULL,

    tipo_abastecimiento ENUM('PROPIO', 'PROVEEDOR')
        NOT NULL,

    bodega_id BIGINT NULL,

    proveedor_id BIGINT NULL,

    cantidad INT NOT NULL,

    estado ENUM(
        'RESERVADO',
        'SOLICITADO',
        'CONFIRMADO',
        'DESPACHADO',
        'ENTREGADO',
        'CANCELADO'
    ) NOT NULL,

    fecha_creacion DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    fecha_actualizacion DATETIME NULL,

    CONSTRAINT fk_abastecimiento_detalle
        FOREIGN KEY (detalle_pedido_id)
        REFERENCES detalle_pedido(id),

    CONSTRAINT fk_abastecimiento_bodega
        FOREIGN KEY (bodega_id)
        REFERENCES bodega(id),

    CONSTRAINT fk_abastecimiento_proveedor
        FOREIGN KEY (proveedor_id)
        REFERENCES proveedor(id),

    CONSTRAINT chk_abastecimiento_cantidad
        CHECK (cantidad > 0),

    CONSTRAINT chk_abastecimiento_origen
        CHECK (
            (
                tipo_abastecimiento = 'PROPIO'
                AND bodega_id IS NOT NULL
                AND proveedor_id IS NULL
            )
            OR
            (
                tipo_abastecimiento = 'PROVEEDOR'
                AND proveedor_id IS NOT NULL
                AND bodega_id IS NULL
            )
        )
);

ALTER TABLE producto_proveedor
ADD COLUMN stock_reservado INT NOT NULL DEFAULT 0;

SHOW COLUMNS FROM producto_proveedor;

SELECT stock_reservado
FROM producto_proveedor
LIMIT 1;

SELECT
    id,
    producto_id,
    bodega_id,
    stock_actual,
    stock_reservado
FROM inventario;

SELECT
    id,
    producto_id,
    proveedor_id,
    stock_informado,
    stock_reservado,
    estado
FROM producto_proveedor;

SELECT *
FROM abastecimiento_pedido;

SELECT
    id,
    numero_pedido,
    estado,
    subtotal,
    total
FROM pedido
ORDER BY id DESC;

SELECT
    dp.id AS detalle_id,
    dp.pedido_id,
    dp.producto_id,
    p.nombre AS producto,
    p.modalidad,
    dp.cantidad,
    dp.precio_unitario,
    dp.subtotal
FROM detalle_pedido dp
INNER JOIN producto p ON p.id = dp.producto_id
WHERE dp.pedido_id = 1;

SELECT
    id,
    producto_id,
    bodega_id,
    stock_actual,
    stock_reservado,
    (stock_actual - stock_reservado) AS stock_disponible
FROM inventario
WHERE producto_id = 2;

SELECT *
FROM abastecimiento_pedido
WHERE detalle_pedido_id = 1;

SELECT id, numero_pedido, estado
FROM pedido
WHERE id = 1;

SELECT
    id,
    producto_id,
    bodega_id,
    stock_actual,
    stock_reservado,
    (stock_actual - stock_reservado) AS stock_disponible
FROM inventario
WHERE producto_id = 2;

SELECT
    id,
    detalle_pedido_id,
    tipo_abastecimiento,
    bodega_id,
    cantidad,
    estado
FROM abastecimiento_pedido
WHERE detalle_pedido_id = 1;

SELECT
    id,
    producto_id,
    proveedor_id,
    stock_informado,
    stock_reservado,
    estado
FROM producto_proveedor
WHERE id = 1;

SELECT *
FROM historial_stock_proveedor
WHERE producto_proveedor_id = 1
ORDER BY id DESC;

SELECT
    id,
    nombre,
    sku,
    modalidad,
    estado
FROM producto;

SELECT id, nombre, estado
FROM categoria_producto;

SELECT
    id,
    producto_id,
    proveedor_id,
    stock_informado,
    stock_reservado,
    (stock_informado - stock_reservado) AS stock_disponible
FROM producto_proveedor
WHERE id = 2;

SELECT
    id,
    detalle_pedido_id,
    tipo_abastecimiento,
    bodega_id,
    proveedor_id,
    cantidad,
    estado
FROM abastecimiento_pedido
WHERE detalle_pedido_id = 3;

SELECT
    id,
    producto_id,
    proveedor_id,
    stock_informado,
    stock_reservado,
    (stock_informado - stock_reservado) AS stock_disponible
FROM producto_proveedor
WHERE id = 2;

SELECT
    id,
    detalle_pedido_id,
    tipo_abastecimiento,
    proveedor_id,
    cantidad,
    estado
FROM abastecimiento_pedido
WHERE detalle_pedido_id = 3;

SELECT
    id,
    producto_id,
    proveedor_id,
    stock_informado,
    stock_reservado,
    (stock_informado - stock_reservado) AS stock_disponible
FROM producto_proveedor
WHERE producto_id = 3
AND proveedor_id = 2;

SELECT *
FROM abastecimiento_pedido
WHERE detalle_pedido_id = 4;

SELECT *
FROM abastecimiento_pedido
WHERE id = 3;

SELECT
    id,
    stock_informado,
    stock_reservado,
    (stock_informado - stock_reservado) AS stock_disponible
FROM producto_proveedor
WHERE id = 2;

SELECT *
FROM abastecimiento_pedido
WHERE id = 3;

SELECT
    id,
    detalle_pedido_id,
    tipo_abastecimiento,
    proveedor_id,
    cantidad,
    estado,
    fecha_actualizacion
FROM abastecimiento_pedido
WHERE id = 3;

SELECT
    i.id AS inventario_id,
    p.id AS producto_id,
    p.nombre AS producto,
    p.sku,
    p.modalidad,
    b.id AS bodega_id,
    b.nombre AS bodega,
    i.stock_actual,
    i.stock_reservado,
    (i.stock_actual - i.stock_reservado) AS stock_disponible
FROM inventario i
INNER JOIN producto p ON i.producto_id = p.id
INNER JOIN bodega b ON i.bodega_id = b.id
WHERE p.estado = 1
ORDER BY p.nombre;

SELECT
    id,
    detalle_pedido_id,
    tipo_abastecimiento,
    bodega_id,
    proveedor_id,
    cantidad,
    estado
FROM abastecimiento_pedido
WHERE detalle_pedido_id = 5;

SELECT
    bodega_id,
    stock_actual,
    stock_reservado,
    stock_actual - stock_reservado AS stock_disponible
FROM inventario
WHERE producto_id = 2;

SELECT
    bodega_id,
    stock_actual,
    stock_reservado
FROM inventario
WHERE producto_id = 2;

SELECT *
FROM abastecimiento_pedido
WHERE detalle_pedido_id = 5;

SELECT
    id,
    producto_id,
    bodega_id,
    stock_actual,
    stock_reservado,
    stock_actual - stock_reservado AS stock_disponible
FROM inventario
WHERE producto_id = 2;

SELECT
    id,
    bodega_id,
    stock_actual,
    stock_reservado,
    stock_actual - stock_reservado AS stock_disponible
FROM inventario
WHERE producto_id = 2;

SELECT *
FROM abastecimiento_pedido
WHERE detalle_pedido_id = 6;

SELECT
    bodega_id,
    stock_actual,
    stock_reservado,
    stock_actual - stock_reservado AS stock_disponible
FROM inventario
WHERE producto_id = 2;

SELECT
    id,
    detalle_pedido_id,
    tipo_abastecimiento,
    cantidad,
    estado,
    fecha_actualizacion
FROM abastecimiento_pedido
WHERE detalle_pedido_id = 6;

SELECT
    ap.id,
    ap.detalle_pedido_id,
    ap.tipo_abastecimiento,
    ap.bodega_id,
    ap.proveedor_id,
    ap.cantidad,
    ap.estado,
    ap.fecha_creacion
FROM abastecimiento_pedido ap
INNER JOIN detalle_pedido dp
    ON ap.detalle_pedido_id = dp.id
WHERE dp.pedido_id = 7;

SELECT *
FROM abastecimiento_pedido
WHERE id = 6;

SELECT
    ap.id,
    ap.detalle_pedido_id,
    ap.tipo_abastecimiento,
    ap.bodega_id,
    ap.proveedor_id,
    ap.cantidad,
    ap.estado
FROM abastecimiento_pedido ap
INNER JOIN detalle_pedido dp
    ON ap.detalle_pedido_id = dp.id
WHERE dp.pedido_id = 8;

SELECT
    id,
    tipo_abastecimiento,
    proveedor_id,
    cantidad,
    estado
FROM abastecimiento_pedido
WHERE id = 9;

SELECT
    id,
    stock_actual,
    stock_reservado
FROM inventario
WHERE producto_id = 2;

SELECT
    id,
    stock_informado,
    stock_reservado
FROM producto_proveedor
WHERE id = 1;

SELECT
    id,
    stock_informado,
    stock_reservado
FROM producto_proveedor
WHERE id = 1;