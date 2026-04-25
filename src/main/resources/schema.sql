CREATE DATABASE IF NOT EXISTS agendamento_odontologico;
USE agendamento_odontologico;

CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    tipo ENUM('ceo', 'gerente', 'atendente') NOT NULL
);

CREATE TABLE IF NOT EXISTS profissionais (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(120) NOT NULL,
    especialidade VARCHAR(120) NOT NULL,
    status ENUM('ativo', 'inativo') NOT NULL DEFAULT 'ativo'
);

CREATE TABLE IF NOT EXISTS servicos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nome_servico VARCHAR(120) NOT NULL,
    duracao INT NOT NULL,
    valor DECIMAL(10,2) NOT NULL,
    status ENUM('ativo', 'inativo') NOT NULL DEFAULT 'ativo'
);

CREATE TABLE IF NOT EXISTS agendamentos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cliente_nome VARCHAR(120) NOT NULL,
    cliente_email VARCHAR(120) NOT NULL,
    cliente_telefone VARCHAR(25) NOT NULL,
    id_profissional BIGINT NOT NULL,
    id_servico BIGINT NOT NULL,
    data_agendamento DATE NOT NULL,
    horario TIME NOT NULL,
    status ENUM('pendente', 'confirmado', 'cancelado', 'concluido') NOT NULL DEFAULT 'pendente',
    observacoes VARCHAR(255),
    CONSTRAINT fk_agendamento_profissional FOREIGN KEY (id_profissional) REFERENCES profissionais(id),
    CONSTRAINT fk_agendamento_servico FOREIGN KEY (id_servico) REFERENCES servicos(id)
);

CREATE TABLE IF NOT EXISTS horarios_bloqueados (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    id_profissional BIGINT NOT NULL,
    data DATE NOT NULL,
    horario TIME NOT NULL,
    motivo VARCHAR(255) NOT NULL,
    CONSTRAINT fk_bloqueio_profissional FOREIGN KEY (id_profissional) REFERENCES profissionais(id)
);

INSERT INTO usuarios (id, nome, email, senha, tipo) VALUES
    (1, 'Administrador', 'admin@clinica.com', 'admin123', 'ceo')
ON DUPLICATE KEY UPDATE
    nome = VALUES(nome),
    senha = VALUES(senha),
    tipo = VALUES(tipo);

INSERT INTO profissionais (id, nome, especialidade, status) VALUES
    (1, 'Dra. Ana Souza', 'Ortodontia', 'ativo'),
    (2, 'Dr. Carlos Lima', 'Implantodontia', 'ativo'),
    (3, 'Dra. Marina Alves', 'Clinico Geral', 'ativo')
ON DUPLICATE KEY UPDATE
    nome = VALUES(nome),
    especialidade = VALUES(especialidade),
    status = VALUES(status);

INSERT INTO servicos (id, nome_servico, duracao, valor, status) VALUES
    (1, 'Limpeza', 30, 120.00, 'ativo'),
    (2, 'Avaliacao Inicial', 45, 150.00, 'ativo'),
    (3, 'Clareamento', 60, 450.00, 'ativo'),
    (4, 'Restauracao', 50, 280.00, 'ativo'),
    (5, 'Extracao Simples', 40, 220.00, 'ativo')
ON DUPLICATE KEY UPDATE
    nome_servico = VALUES(nome_servico),
    duracao = VALUES(duracao),
    valor = VALUES(valor),
    status = VALUES(status);

INSERT INTO horarios_bloqueados (id, id_profissional, data, horario, motivo) VALUES
    (1, 1, '2026-04-30', '12:00:00', 'Intervalo almoco'),
    (2, 2, '2026-04-30', '15:00:00', 'Reuniao interna')
ON DUPLICATE KEY UPDATE
    id_profissional = VALUES(id_profissional),
    data = VALUES(data),
    horario = VALUES(horario),
    motivo = VALUES(motivo);
