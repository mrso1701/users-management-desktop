-- =============================================
-- DDL - CEA 29 Concesionario de Vehículos (MySQL 8)
-- =============================================
CREATE TABLE IF NOT EXISTS concesionarios (
    id_concesionario VARCHAR(50) PRIMARY KEY,
    nombre_concesionario VARCHAR(100) NOT NULL,
    direccion VARCHAR(150),
    nif VARCHAR(50)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
CREATE TABLE IF NOT EXISTS extras (
    id_extra VARCHAR(50) PRIMARY KEY,
    nombre_extra VARCHAR(100) NOT NULL,
    precio_extra DECIMAL(10, 2) NOT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
CREATE TABLE IF NOT EXISTS modelos (
    id_modelo VARCHAR(50) PRIMARY KEY,
    marca VARCHAR(50) NOT NULL,
    nombre_modelo VARCHAR(50) NOT NULL,
    potencia_fiscal DECIMAL(5, 2),
    cilindrada VARCHAR(20),
    precio_base DECIMAL(12, 2) NOT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
CREATE TABLE IF NOT EXISTS modelo_extra (
    id_modelo VARCHAR(50) NOT NULL,
    id_extra VARCHAR(50) NOT NULL,
    es_estandar BOOLEAN DEFAULT FALSE,
    PRIMARY KEY (id_modelo, id_extra),
    INDEX idx_modelo_extra_extra (id_extra),
    CONSTRAINT fk_modelo_extra_modelo FOREIGN KEY (id_modelo) REFERENCES modelos(id_modelo) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_modelo_extra_extra FOREIGN KEY (id_extra) REFERENCES extras(id_extra) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
CREATE TABLE IF NOT EXISTS servicios_oficiales (
    nif_servicio VARCHAR(50) PRIMARY KEY,
    nombre_tienda VARCHAR(100) NOT NULL,
    direccion VARCHAR(150),
    id_concesionario VARCHAR(50),
    INDEX idx_serv_oficiales_concesionario (id_concesionario),
    CONSTRAINT fk_servicio_concesionario FOREIGN KEY (id_concesionario) REFERENCES concesionarios(id_concesionario) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
CREATE TABLE IF NOT EXISTS vehiculos (
    numero_bastidor VARCHAR(50) PRIMARY KEY,
    id_modelo VARCHAR(50) NOT NULL,
    ubicacion_actual VARCHAR(100),
    estado VARCHAR(50),
    INDEX idx_vehiculos_modelo (id_modelo),
    CONSTRAINT fk_vehiculo_modelo FOREIGN KEY (id_modelo) REFERENCES modelos(id_modelo) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
CREATE TABLE IF NOT EXISTS vendedores (
    nif_vendedor VARCHAR(50) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    direccion VARCHAR(150),
    id_concesionario VARCHAR(50),
    INDEX idx_vendedores_concesionario (id_concesionario),
    CONSTRAINT fk_vendedor_concesionario FOREIGN KEY (id_concesionario) REFERENCES concesionarios(id_concesionario) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
CREATE TABLE IF NOT EXISTS ventas (
    id_venta VARCHAR(50) PRIMARY KEY,
    numero_bastidor VARCHAR(50) NOT NULL,
    nif_vendedor VARCHAR(50) NOT NULL,
    nif_cliente VARCHAR(50) NOT NULL,
    precio_final DECIMAL(12, 2) NOT NULL,
    metodo_pago VARCHAR(50),
    fecha_entrega DATE,
    origen VARCHAR(50),
    INDEX idx_ventas_bastidor (numero_bastidor),
    INDEX idx_ventas_vendedor (nif_vendedor),
    CONSTRAINT fk_venta_vehiculo FOREIGN KEY (numero_bastidor) REFERENCES vehiculos(numero_bastidor) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_ventas_vendedor FOREIGN KEY (nif_vendedor) REFERENCES vendedores(nif_vendedor) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;