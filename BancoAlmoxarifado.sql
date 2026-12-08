-- MODELAGEM FISICA DO BANCO

CREATE DATABASE IF NOT EXISTS industria_bebidas
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE industria_bebidas;

CREATE TABLE usuario (
                         id INT AUTO_INCREMENT PRIMARY KEY,
                         nome VARCHAR(100) NOT NULL,
                         login VARCHAR(50) NOT NULL UNIQUE,
                         senha VARCHAR(255) NOT NULL,
                         ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE setor (
                       id INT AUTO_INCREMENT PRIMARY KEY,
                       nome VARCHAR(100) NOT NULL,
                       descricao VARCHAR(255) NOT NULL,
                       ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE fornecedor (
                            id INT AUTO_INCREMENT PRIMARY KEY,
                            nome VARCHAR(150) NOT NULL,
                            cnpj VARCHAR(14) NOT NULL UNIQUE,
                            telefone VARCHAR(20),
                            ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE insumo (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        nome VARCHAR(150) NOT NULL,
                        unidade_medida VARCHAR(5) NOT NULL,
                        quantidade_atual DECIMAL(10,3) NOT NULL DEFAULT 0.000,
                        estoque_minimo DECIMAL(10,3) NOT NULL,
                        fornecedor_id INT NOT NULL,
                        ativo BOOLEAN NOT NULL DEFAULT TRUE,
                        CONSTRAINT fk_insumo_fornecedor FOREIGN KEY (fornecedor_id) REFERENCES fornecedor(id),
                        CONSTRAINT chk_insumo_unidade CHECK (unidade_medida IN ('UN', 'KG', 'L')),
                        CONSTRAINT chk_insumo_saldos CHECK (quantidade_atual >= 0 AND estoque_minimo >= 0)
);

CREATE TABLE movimentacao (
                              id INT AUTO_INCREMENT PRIMARY KEY,
                              insumo_id INT NOT NULL,
                              tipo VARCHAR(10) NOT NULL,
                              quantidade DECIMAL(10,3) NOT NULL,
                              setor_id INT NULL,
                              usuario_id INT NOT NULL,
                              data_movimentacao DATE NOT NULL,
                              data_registro DATETIME NOT NULL,
                              lote VARCHAR(50) NULL,
                              validade DATE NULL,
                              saldo_anterior DECIMAL(10,3) NOT NULL,
                              saldo_atual DECIMAL(10,3) NOT NULL,
                              CONSTRAINT fk_movimentacao_insumo FOREIGN KEY (insumo_id) REFERENCES insumo(id),
                              CONSTRAINT fk_movimentacao_setor FOREIGN KEY (setor_id) REFERENCES setor(id),
                              CONSTRAINT fk_movimentacao_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id),
                              CONSTRAINT chk_movimentacao_tipo CHECK (tipo IN ('ENTRADA', 'SAIDA')),
                              CONSTRAINT chk_movimentacao_qtd CHECK (quantidade > 0)
);