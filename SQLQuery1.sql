-- CREAR BASE DE DATOS DE PRACTICA
CREATE DATABASE ValExpress;
GO

USE ValExpress;
GO

-- 1. TABLA addressee
CREATE TABLE addressee (
    id INT PRIMARY KEY IDENTITY(1,1),
    full_name VARCHAR(100) NOT NULL,
    document_type varchar(50) NOT NULL,
    document_number numeric(8) NOT NULL,
    ponhe numeric(9) NOT NULL,
    created_at  DATETIME2     NOT NULL DEFAULT GETDATE(),
    updated_at  DATETIME2     NOT NULL DEFAULT GETDATE(),
    deleted_at  DATETIME2     NULL,
    restored_at DATETIME2     NULL
);
GO

-- 2. TABLA record
CREATE TABLE curso (
    id INT PRIMARY KEY IDENTITY(1,1),
    addressee_id INT NOT NULL,
    sender_id INT NOT NULL,
    created_at  DATETIME2     NOT NULL DEFAULT GETDATE(),
    updated_at  DATETIME2     NOT NULL DEFAULT GETDATE(),
    deleted_at  DATETIME2     NULL,
    restored_at DATETIME2     NULL
);
GO

-- 3. TABLA sender
CREATE TABLE nota (
    id INT PRIMARY KEY IDENTITY(1,1),
    full_name VARCHAR(100) NOT NULL,
    workplace varchar(100) NOT NULL
);
GO

--4. TABLA Shipment
CREATE TABLE Shipment (
    id INT PRIMARY KEY IDENTITY(1,1),
    package_weight numeric(50) NOT NULL,
    package_size numeric(50) NOT NULL,
    delivery_location VARCHAR(100) NOT NULL
);
GO

--5. Tabla ubigeo 
CREATE TABLE ubigeo (
    id INT PRIMARY KEY IDENTITY(1,1),
    department varchar(50) NOT NULL, 
    Province varchar(50) NOT NULL,
    district varchar(50) NOT NULL
);
GO 

Select * from ubigeo;
go

