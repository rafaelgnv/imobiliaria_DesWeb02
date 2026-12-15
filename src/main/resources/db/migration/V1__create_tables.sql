CREATE TABLE clientes (
    id INT(11) NOT NULL AUTO_INCREMENT,
    nome_cliente VARCHAR(255) NOT NULL,
    cpf VARCHAR(11) NOT NULL UNIQUE,
    telefone VARCHAR(12),
    email VARCHAR(100) NOT NULL,
    dt_nascimento DATE,
    PRIMARY KEY (id)
);

CREATE TABLE imoveis (
    id INT(11) NOT NULL AUTO_INCREMENT,
    tipo_imovel VARCHAR(50) NOT NULL,
    endereco VARCHAR(255) NOT NULL,
    cep VARCHAR(10) NOT NULL,
    dormitorios INT,
    banheiros INT,
    suites INT,
    metragem INT,
    valor_aluguel_sug DECIMAL(10,2) NOT NULL,
    obs TEXT,
    PRIMARY KEY (id)
);

CREATE TABLE locacao (
    id INT(11) NOT NULL AUTO_INCREMENT,
    id_imovel INT(11) NOT NULL,
    id_inquilino INT(11) NOT NULL,
    ativo TINYINT(1) NOT NULL DEFAULT 1,
    data_inicio DATE NOT NULL,
    data_fim DATE,
    dia_vencimento INT NOT NULL,
    perc_multa DECIMAL(5,2),
    valor_aluguel DECIMAL(10,2) NOT NULL,
    obs TEXT,
    PRIMARY KEY (id),
    CONSTRAINT fk_locacao_imovel FOREIGN KEY (id_imovel) REFERENCES imoveis(id),
    CONSTRAINT fk_locacao_inquilino FOREIGN KEY (id_inquilino) REFERENCES clientes(id)
);

CREATE TABLE alugueis (
    id INT NOT NULL AUTO_INCREMENT,
    id_locacao INT(11) NOT NULL,
    dt_vencimento DATE NOT NULL,
    valor_pago DECIMAL(10,2),
    obs TEXT,
    PRIMARY KEY (id),
    CONSTRAINT fk_alugueis_locacao FOREIGN KEY (id_locacao) REFERENCES locacao(id)
);