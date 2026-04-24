USE agendamento_odontologico;

ALTER TABLE usuarios
MODIFY COLUMN tipo ENUM('admin', 'user', 'ceo', 'gerente', 'atendente') NOT NULL;

UPDATE usuarios
SET tipo = 'admin'
WHERE id > 0
  AND tipo NOT IN ('admin', 'user', 'ceo', 'gerente', 'atendente');

UPDATE usuarios
SET tipo = 'ceo'
WHERE id > 0
  AND tipo = 'admin';

UPDATE usuarios
SET tipo = 'atendente'
WHERE id > 0
  AND tipo = 'user';

ALTER TABLE usuarios
MODIFY COLUMN tipo ENUM('ceo', 'gerente', 'atendente') NOT NULL;
