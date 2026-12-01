-- AGREGAR ESTUDIANTES
INSERT INTO addressee (full_name, document_type, document_number,ponhe)
VALUES
('Juan', 'DNI', 12345678, 1234567809);

GO

INSERT INTO record (addressee_id, sender_id)
VALUES
(1,1);
GO

INSERT INTO sender (full_name, workplace)
VALUES
('Tomas', 'Cañete');
GO

INSERT INTO sender (full_name, workplace)
VALUES
('Tomas', 'Cañete');
GO

SELECT
    e.id,
    e.full_name,
    e.document_type,
    c.document_number AS record,
    n.sender
FROM addressee e
INNER JOIN nota n
    ON e.id = n.addressee_id
INNER JOIN curso c
    ON n.record_id = c.id;
GO


INSERT INTO addressee (dni, nombres, apellidos, email, telefono) VALUES
('70000001', N'Ana', N'Torres Ruiz', 'alumno1@correo.com', '900000001'),
('70000002', N'Luis', N'Ramos Díaz', 'alumno2@correo.com', '900000002'),
('70000003', N'María', N'Quispe Flores', 'alumno3@correo.com', '900000003'),
('70000004', N'José', N'Huamán Soto', 'alumno4@correo.com', '900000004'),
('70000005', N'Carla', N'Mendoza Vega', 'alumno5@correo.com', '900000005'),
('70000006', N'Pedro', N'Salas Núñez', 'alumno6@correo.com', '900000006'),
('70000007', N'Lucía', N'Paredes León', 'alumno7@correo.com', '900000007'),
('70000008', N'Diego', N'Castro Rojas', 'alumno8@correo.com', '900000008'),
('70000009', N'Rosa', N'Chávez Luna', 'alumno9@correo.com', '900000009'),
('70000010', N'Jorge', N'Vargas Peña', 'alumno10@correo.com', '900000010');
