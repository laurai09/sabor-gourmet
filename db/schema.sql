-- =========================================================================
-- Script de base de datos - Sabor Gourmet
-- Motor: MySQL 8.x
-- Uso:  mysql -u root -p < schema.sql
-- =========================================================================

CREATE DATABASE IF NOT EXISTS sabor_gourmet
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE sabor_gourmet;

-- -------------------------------------------------------------------------
-- Tabla: usuarios (clientes y administradores de emprendimientos)
-- -------------------------------------------------------------------------
CREATE TABLE usuarios (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(120)  NOT NULL,
    correo          VARCHAR(150)  NOT NULL UNIQUE,
    password_hash   VARCHAR(255)  NOT NULL,   -- salt:hash (SHA-256), nunca texto plano
    rol             ENUM('CLIENTE','ADMIN') NOT NULL DEFAULT 'CLIENTE',
    activo          BOOLEAN       NOT NULL DEFAULT TRUE,
    fecha_registro  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- -------------------------------------------------------------------------
-- Tabla: restaurantes (emprendimientos gastronómicos)
-- -------------------------------------------------------------------------
CREATE TABLE restaurantes (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(150) NOT NULL,
    categoria       VARCHAR(60)  NOT NULL,
    direccion       VARCHAR(200),
    telefono        VARCHAR(30),
    id_propietario  INT NOT NULL,
    activo          BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_restaurante_propietario
        FOREIGN KEY (id_propietario) REFERENCES usuarios(id)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- -------------------------------------------------------------------------
-- Tabla: productos (menú + control de inventario)
-- -------------------------------------------------------------------------
CREATE TABLE productos (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    id_restaurante  INT NOT NULL,
    nombre          VARCHAR(150) NOT NULL,
    descripcion     VARCHAR(400),
    precio          DECIMAL(10,2) NOT NULL,
    stock           INT NOT NULL DEFAULT 0,
    disponible      BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_producto_restaurante
        FOREIGN KEY (id_restaurante) REFERENCES restaurantes(id)
        ON DELETE CASCADE,
    CONSTRAINT chk_precio_positivo CHECK (precio >= 0),
    CONSTRAINT chk_stock_no_negativo CHECK (stock >= 0)
) ENGINE=InnoDB;

-- -------------------------------------------------------------------------
-- Tabla: pedidos
-- -------------------------------------------------------------------------
CREATE TABLE pedidos (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente      INT NOT NULL,
    id_restaurante  INT NOT NULL,
    fecha           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado          ENUM('PENDIENTE','CONFIRMADO','EN_PREPARACION','ENTREGADO','CANCELADO')
                    NOT NULL DEFAULT 'PENDIENTE',
    total           DECIMAL(10,2) NOT NULL DEFAULT 0,
    CONSTRAINT fk_pedido_cliente
        FOREIGN KEY (id_cliente) REFERENCES usuarios(id),
    CONSTRAINT fk_pedido_restaurante
        FOREIGN KEY (id_restaurante) REFERENCES restaurantes(id)
) ENGINE=InnoDB;

-- -------------------------------------------------------------------------
-- Tabla: detalle_pedido
-- -------------------------------------------------------------------------
CREATE TABLE detalle_pedido (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido         INT NOT NULL,
    id_producto       INT NOT NULL,
    nombre_producto   VARCHAR(150) NOT NULL, -- desnormalizado (histórico del ticket)
    cantidad          INT NOT NULL,
    precio_unitario   DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_detalle_pedido
        FOREIGN KEY (id_pedido) REFERENCES pedidos(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto
        FOREIGN KEY (id_producto) REFERENCES productos(id),
    CONSTRAINT chk_cantidad_positiva CHECK (cantidad > 0)
) ENGINE=InnoDB;

-- -------------------------------------------------------------------------
-- Índices adicionales para consultas frecuentes (rendimiento)
-- -------------------------------------------------------------------------
CREATE INDEX idx_productos_restaurante ON productos(id_restaurante);
CREATE INDEX idx_pedidos_cliente ON pedidos(id_cliente);
CREATE INDEX idx_pedidos_restaurante_fecha ON pedidos(id_restaurante, fecha);

-- -------------------------------------------------------------------------
-- Usuario de aplicación con privilegios mínimos (principio de menor
-- privilegio: la app NO debe conectarse como root)
-- -------------------------------------------------------------------------
CREATE USER IF NOT EXISTS 'saborgourmet_app'@'localhost' IDENTIFIED BY 'CAMBIA_ESTA_CONTRASENA';
GRANT SELECT, INSERT, UPDATE, DELETE ON sabor_gourmet.* TO 'saborgourmet_app'@'localhost';
FLUSH PRIVILEGES;

-- -------------------------------------------------------------------------
-- Datos de prueba (ambiente de desarrollo/pruebas)
-- Contraseña de ejemplo para ambos usuarios: "123456"
-- (hash generado con PasswordUtil - SHA-256 con salt aleatorio;
--  este valor es solo ilustrativo, genera el tuyo ejecutando la app)
-- -------------------------------------------------------------------------
INSERT INTO usuarios (nombre, correo, password_hash, rol) VALUES
('Administrador Demo', 'admin@saborgourmet.com', 'REEMPLAZAR_CON_HASH_GENERADO', 'ADMIN'),
('Cliente Demo', 'cliente@saborgourmet.com', 'REEMPLAZAR_CON_HASH_GENERADO', 'CLIENTE');

INSERT INTO restaurantes (nombre, categoria, direccion, telefono, id_propietario) VALUES
('Sabor Gourmet - Cocina Guaduas', 'Restaurante', 'Cra 5 # 10-20, Guaduas', '3001234567', 1);

INSERT INTO productos (id_restaurante, nombre, descripcion, precio, stock) VALUES
(1, 'Bandeja paisa', 'Plato típico con frijoles, arroz, carne y arepa', 22000, 15),
(1, 'Ajiaco santafereño', 'Sopa típica con pollo, papa y mazorca', 18000, 10),
(1, 'Limonada de coco', 'Bebida refrescante', 8000, 30);
