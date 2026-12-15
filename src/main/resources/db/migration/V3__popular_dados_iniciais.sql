-- Clientes extras (CPFs distintos do teste anterior)
INSERT INTO clientes (nome_cliente, cpf, telefone, email, dt_nascimento) VALUES
('Carlos Eduardo Souza', '22233344455', '98988881111', 'carlos.souza@email.com', '1988-03-22'),
('Ana Beatriz Lima', '33344455566', '98988882222', 'ana.lima@email.com', '1995-07-10'),
('João Pedro Martins', '44455566677', '99988883333', 'joao.martins@email.com', '1990-11-05'),
('Fernanda Costa Rocha', '55566677788', '85988884444', 'fernanda.rocha@email.com', '1985-01-30');

-- Imóveis variados (valor_aluguel_sug representando o valor da diária)
INSERT INTO imoveis (tipo_imovel, endereco, cidade, cep, dormitorios, banheiros, suites, metragem, valor_aluguel_sug, obs) VALUES
('Apartamento', 'Rua das Gaivotas, 210 - Ponta d Areia', 'São Luís', '65075-441', 3, 2, 1, 95, 250.00, 'Vista mar, mobiliado'),
('Casa', 'Rua do Passeio, 45 - Centro', 'São Luís', '65015-370', 4, 3, 2, 180, 380.00, 'Quintal amplo e garagem para 2 carros'),
('Kitnet', 'Av. Jerônimo de Albuquerque, 500', 'São Luís', '65060-645', 1, 1, 0, 32, 120.00, 'Próximo a universidades'),
('Apartamento', 'Av. Bernardo Sayão, 1200', 'Imperatriz', '65907-000', 2, 2, 1, 70, 190.00, 'Condomínio com piscina'),
('Casa', 'Rua Paraíba, 88 - Nova Imperatriz', 'Imperatriz', '65907-100', 3, 2, 1, 140, 280.00, 'Rua arborizada'),
('Cobertura', 'Av. Beira Mar, 3100 - Meireles', 'Fortaleza', '60165-121', 4, 4, 3, 210, 550.00, 'Cobertura duplex com jacuzzi'),
('Apartamento', 'Av. Boa Viagem, 1500', 'Recife', '51011-000', 2, 1, 1, 68, 230.00, 'Frente para a praia'),
('Kitnet', 'Rua do Hospício, 320', 'Recife', '50060-080', 1, 1, 0, 30, 110.00, 'Prática e central');

-- Locações iniciais (uma confirmada futura e uma encerrada no passado)
INSERT INTO locacao (id_imovel, id_inquilino, ativo, data_inicio, data_fim, dia_vencimento, perc_multa, valor_aluguel, obs) VALUES
(
    (SELECT id FROM imoveis WHERE cep = '65075-441' LIMIT 1),
    (SELECT id FROM clientes WHERE cpf = '22233344455' LIMIT 1),
    1,
    '2027-01-10',
    '2027-01-20',
    10,
    2.00,
    2500.00,
    'Locação confirmada para janeiro/2027 (10 diárias)'
),
(
    (SELECT id FROM imoveis WHERE cep = '65015-370' LIMIT 1),
    (SELECT id FROM clientes WHERE cpf = '33344455566' LIMIT 1),
    0,
    '2025-05-01',
    '2025-05-05',
    5,
    2.00,
    1520.00,
    'Locação encerrada em 2025 (4 diárias)'
);
