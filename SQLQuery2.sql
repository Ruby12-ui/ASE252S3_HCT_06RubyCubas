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
