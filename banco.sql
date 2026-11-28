-- =====================================================================
-- Banco de dados do Sistema Almoxarifado (MySQL)
--
-- Não é obrigatório rodar este script: o sistema cria o banco e as
-- tabelas sozinho na primeira vez que abre.
-- Use-o para conferência ou para colocar os dados de exemplo do final.
-- (No MySQL Workbench: File > Open SQL Script, depois o raio para executar.)
-- =====================================================================

CREATE DATABASE IF NOT EXISTS almoxarifado;
USE almoxarifado;

CREATE TABLE IF NOT EXISTS pessoa (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nome      VARCHAR(150) NOT NULL,
    matricula VARCHAR(50)  NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS funcionario (
    id     INT PRIMARY KEY,
    funcao VARCHAR(100) NOT NULL,
    FOREIGN KEY (id) REFERENCES pessoa(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS ferramenta (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    nome             VARCHAR(150) NOT NULL,
    descricao        VARCHAR(255),
    quantidade_total INT NOT NULL CHECK (quantidade_total >= 0)
);

-- Cada linha é uma retirada. Enquanto data_devolucao estiver vazia (NULL),
-- a ferramenta está com o funcionário.
CREATE TABLE IF NOT EXISTS emprestimo (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    ferramenta_id  INT NOT NULL,
    funcionario_id INT NOT NULL,
    data_retirada  DATE NOT NULL,
    data_devolucao DATE,
    FOREIGN KEY (ferramenta_id)  REFERENCES ferramenta(id),
    FOREIGN KEY (funcionario_id) REFERENCES funcionario(id),
    CHECK (data_devolucao IS NULL OR data_devolucao >= data_retirada)
);

-- ------------------------- dados de exemplo -------------------------
INSERT INTO pessoa (nome, matricula) VALUES
    ('José Pereira',   'M001'),
    ('Antônio Souza',  'M002'),
    ('Francisco Lima', 'M003');

INSERT INTO funcionario (id, funcao)
SELECT id, CASE matricula WHEN 'M001' THEN 'Pedreiro'
                          WHEN 'M002' THEN 'Servente'
                          ELSE 'Eletricista' END
FROM pessoa WHERE matricula IN ('M001', 'M002', 'M003');

INSERT INTO ferramenta (nome, descricao, quantidade_total) VALUES
    ('Pá',                 'Pá de bico cabo longo',     6),
    ('Picareta',           'Picareta com cabo',         4),
    ('Enxada',             'Enxada larga',              5),
    ('Carro de mão',       'Carrinho de mão 60 L',      3),
    ('Colher de pedreiro', 'Colher 8 polegadas',        8),
    ('Alicate',            'Alicate universal isolado', 4);
