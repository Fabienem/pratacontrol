CREATE DATABASE IF NOT EXISTS pratacontrol
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE pratacontrol;

CREATE TABLE IF NOT EXISTS cliente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    cpf VARCHAR(20) UNIQUE,
    telefone VARCHAR(30),
    email VARCHAR(120),
    endereco VARCHAR(200)
);

CREATE TABLE IF NOT EXISTS joia (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    material VARCHAR(60) NOT NULL,
    tamanho VARCHAR(30),
    peso DECIMAL(10, 2),
    estoque INT NOT NULL DEFAULT 0,
    preco DECIMAL(10, 2) NOT NULL
);

CREATE TABLE IF NOT EXISTS usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(50) NOT NULL UNIQUE,
    senha VARCHAR(100) NOT NULL,
    perfil VARCHAR(30) NOT NULL,
    ativo TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS venda (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    id_joia INT NOT NULL,
    quantidade INT NOT NULL,
    valor_total DECIMAL(10, 2) NOT NULL,
    garantia VARCHAR(100),
    data_venda DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_venda_cliente FOREIGN KEY (id_cliente) REFERENCES cliente(id),
    CONSTRAINT fk_venda_joia FOREIGN KEY (id_joia) REFERENCES joia(id)
);

INSERT INTO usuario (login, senha, perfil, ativo)
SELECT 'admin', '1234', 'Administrador', 1
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE login = 'admin');

INSERT INTO usuario (login, senha, perfil, ativo)
SELECT 'balcao', '1234', 'Operador', 1
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE login = 'balcao');