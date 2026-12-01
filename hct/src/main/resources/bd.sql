-- =====================================================================
-- Base de datos: courier_db (SQL Server)
-- Ejecutar manualmente en SSMS / Azure Data Studio (usa GO).
-- =====================================================================
IF DB_ID('courier_db') IS NULL CREATE DATABASE courier_db;
GO
USE courier_db;
GO

-- ---------------------------------------------------------------- ubigeo
IF OBJECT_ID('dbo.ubigeo') IS NULL
CREATE TABLE dbo.ubigeo (
    id          INT IDENTITY(1,1) PRIMARY KEY,
    department  VARCHAR(50) NOT NULL,
    province    VARCHAR(50) NOT NULL,
    district    VARCHAR(50) NOT NULL
);
GO

-- ---------------------------------------------------------------- sender
IF OBJECT_ID('dbo.sender') IS NULL
CREATE TABLE dbo.sender (
    sender_id   INT IDENTITY(1,1) PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL,
    workplace   VARCHAR(100) NOT NULL
);
GO

-- ------------------------------------------------------------- addressee
IF OBJECT_ID('dbo.addressee') IS NULL
CREATE TABLE dbo.addressee (
    code_id          INT IDENTITY(1,1) PRIMARY KEY,
    full_name        VARCHAR(100) NOT NULL,
    document_type    VARCHAR(50)  NOT NULL,
    document_number  NUMERIC(8,0) NOT NULL,
    phone            NUMERIC(9,0) NOT NULL,
    gmail            VARCHAR(100) NULL,
    created_at       DATETIME2    NOT NULL DEFAULT SYSDATETIME(),
    updated_at       DATETIME2    NULL,
    deleted_at       DATETIME2    NULL,   -- NULL = activo
    restored_at      DATETIME2    NULL,
    CONSTRAINT uq_addressee_document UNIQUE (document_number)
);
GO

-- ---------------------------------------------------------------- record
IF OBJECT_ID('dbo.record') IS NULL
CREATE TABLE dbo.record (
    record_id     INT IDENTITY(1,1) PRIMARY KEY,
    addressee_id  INT NOT NULL,
    sender_id     INT NOT NULL,
    restored_at   DATETIME2 NULL,
    created_at    DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updated_at    DATETIME2 NULL,
    deleted_at    DATETIME2 NULL,
    CONSTRAINT fk_record_addressee FOREIGN KEY (addressee_id) REFERENCES dbo.addressee(code_id),
    CONSTRAINT fk_record_sender    FOREIGN KEY (sender_id)    REFERENCES dbo.sender(sender_id)
);
GO

-- -------------------------------------------------------------- shipment
IF OBJECT_ID('dbo.shipment') IS NULL
CREATE TABLE dbo.shipment (
    code_id            INT IDENTITY(1,1) PRIMARY KEY,
    package_weight     NUMERIC(10,2) NOT NULL,
    package_size       NUMERIC(10,2) NOT NULL,
    delivery_location  VARCHAR(100)  NOT NULL,
    record_code_id     INT NOT NULL,
    ubigeo_id          INT NULL,
    CONSTRAINT fk_shipment_record FOREIGN KEY (record_code_id) REFERENCES dbo.record(record_id),
    CONSTRAINT fk_shipment_ubigeo FOREIGN KEY (ubigeo_id)      REFERENCES dbo.ubigeo(id)
);
GO

-- ================================================================ DATOS
INSERT INTO dbo.ubigeo (department, province, district) VALUES
('Lima', 'Lima', 'Miraflores'),
('Lima', 'Lima', 'San Isidro'),
('Lima', 'Lima', 'Surco'),
('Callao', 'Callao', 'Bellavista'),
('Arequipa', 'Arequipa', 'Cayma');

INSERT INTO dbo.sender (full_name, workplace) VALUES
('Rubí Villanueva Cubas', 'Courier Express SAC'),
('Carlos Mendoza Ríos', 'Logística Andina'),
('Lucía Paredes Soto', 'Envíos del Sur');

-- 12 destinatarios (mínimo 10 para probar exportación)
INSERT INTO dbo.addressee (full_name, document_type, document_number, phone, gmail) VALUES
('Ana María Torres Quispe',    'DNI', 70123451, 987654321, 'ana.torres@gmail.com'),
('Luis Alberto Ramos Díaz',    'DNI', 70123452, 987654322, 'luis.ramos@gmail.com'),
('María Fernanda Vega Rojas',  'DNI', 70123453, 987654323, 'maria.vega@gmail.com'),
('Jorge Luis Castillo Pérez',  'DNI', 70123454, 987654324, 'jorge.castillo@gmail.com'),
('Carmen Rosa Flores Huamán',  'DNI', 70123455, 987654325, 'carmen.flores@gmail.com'),
('Pedro Pablo Salazar León',   'DNI', 70123456, 987654326, 'pedro.salazar@gmail.com'),
('Rosa Elena Medina Cruz',     'DNI', 70123457, 987654327, 'rosa.medina@gmail.com'),
('Miguel Ángel Chávez Soto',   'DNI', 70123458, 987654328, 'miguel.chavez@gmail.com'),
('Patricia Gómez Navarro',     'DNI', 70123459, 987654329, 'patricia.gomez@gmail.com'),
('Diego Armando Ponce Silva',  'DNI', 70123460, 987654330, NULL),
('Sofía Alejandra Rivas Luna', 'DNI', 70123461, 987654331, 'sofia.rivas@gmail.com'),
('Héctor Manuel Ortiz Vargas', 'DNI', 70123462, 987654332, 'hector.ortiz@gmail.com');

INSERT INTO dbo.record (addressee_id, sender_id) VALUES (1, 1), (2, 2), (3, 3);

INSERT INTO dbo.shipment (package_weight, package_size, delivery_location, record_code_id, ubigeo_id) VALUES
(2.50, 0.30, 'Av. Larco 345, Miraflores', 1, 1),
(5.00, 0.80, 'Calle Los Pinos 120, San Isidro', 2, 2),
(1.20, 0.15, 'Jr. Bolognesi 88, Bellavista', 3, 4);
GO
