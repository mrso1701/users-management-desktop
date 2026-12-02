-- =============================================
-- DML - Datos de prueba CEA 29 (MySQL 8)
-- =============================================
INSERT IGNORE INTO concesionarios (
        id_concesionario,
        nombre_concesionario,
        direccion,
        nif
    )
VALUES (
        'CONC-01',
        'AutoCaribe Cartagena',
        'Av. Pedro de Heredia #45-12, Cartagena',
        '900111222-1'
    ),
    (
        'CONC-02',
        'Motores del Norte',
        'Calle 72 #54-30, Barranquilla',
        '900333444-2'
    );
INSERT IGNORE INTO servicios_oficiales (
        nif_servicio,
        nombre_tienda,
        direccion,
        id_concesionario
    )
VALUES (
        'SERV-01',
        'Taller Oficial Bocagrande',
        'Cra. 3 #8-15, Cartagena',
        'CONC-01'
    ),
    (
        'SERV-02',
        'Servicio Express El Prado',
        'Cra. 54 #70-20, Barranquilla',
        'CONC-02'
    );
INSERT IGNORE INTO modelos (
        id_modelo,
        marca,
        nombre_modelo,
        potencia_fiscal,
        cilindrada,
        precio_base
    )
VALUES (
        'MOD-01',
        'Toyota',
        'Corolla Cross',
        14.50,
        '1800cc',
        125000000.00
    ),
    (
        'MOD-02',
        'Mazda',
        'CX-30',
        15.20,
        '2000cc',
        132000000.00
    ),
    (
        'MOD-03',
        'Renault',
        'Duster Iconic',
        12.80,
        '1300cc',
        98000000.00
    );
INSERT IGNORE INTO extras (id_extra, nombre_extra, precio_extra)
VALUES ('EXT-01', 'Aire Acondicionado Dual', 2500000.00),
    ('EXT-02', 'Techo Panorámico', 4800000.00),
    ('EXT-03', 'Sensores 360 y Cámara', 3200000.00);
INSERT IGNORE INTO modelo_extra (id_modelo, id_extra, es_estandar)
VALUES ('MOD-01', 'EXT-01', TRUE),
    ('MOD-01', 'EXT-03', FALSE),
    ('MOD-02', 'EXT-01', TRUE),
    ('MOD-02', 'EXT-02', FALSE),
    ('MOD-03', 'EXT-01', TRUE);
INSERT IGNORE INTO vehiculos (
        numero_bastidor,
        id_modelo,
        ubicacion_actual,
        estado
    )
VALUES (
        '1HGCM82633A123456',
        'MOD-01',
        'CONC-01',
        'DISPONIBLE'
    ),
    (
        '3VWFE21C04M000001',
        'MOD-02',
        'CONC-01',
        'VENDIDO'
    ),
    (
        'JHMFA16586S012345',
        'MOD-03',
        'CONC-02',
        'DISPONIBLE'
    ),
    (
        '5YJ3E1EA7KF123789',
        'MOD-01',
        'CONC-02',
        'VENDIDO'
    ),
    (
        'WBA3B1C50DF123999',
        'MOD-02',
        'SERV-01',
        'DISPONIBLE'
    );
INSERT IGNORE INTO vendedores (
        nif_vendedor,
        nombre_completo,
        direccion,
        id_concesionario
    )
VALUES (
        '1047400111',
        'Carlos Mendoza',
        'Manga Calle Real #20-10',
        'CONC-01'
    ),
    (
        '1047400222',
        'Laura Gómez',
        'Crespo Av. 1 #65-14',
        'CONC-01'
    ),
    (
        '1047400333',
        'Andrés Felipe Torres',
        'Alto Prado Calle 76 #50-12',
        'CONC-02'
    );
INSERT IGNORE INTO ventas (
        id_venta,
        numero_bastidor,
        nif_vendedor,
        nif_cliente,
        precio_final,
        metodo_pago,
        fecha_entrega,
        origen
    )
VALUES (
        'VTA-001',
        '3VWFE21C04M000001',
        '1047400111',
        '73100200',
        136800000.00,
        'FINANCIADO',
        '2026-10-15',
        'CONCESIONARIO'
    ),
    (
        'VTA-002',
        '5YJ3E1EA7KF123789',
        '1047400333',
        '45600700',
        128200000.00,
        'CONTADO',
        '2026-11-10',
        'SERVICIO_OFICIAL'
    );