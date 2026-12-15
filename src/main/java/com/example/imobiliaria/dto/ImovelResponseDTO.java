package com.example.imobiliaria.dto;

import java.math.BigDecimal;

public record ImovelResponseDTO(
        Integer id,
        String tipoImovel,
        String endereco,
        String cidade,
        String cep,
        Integer dormitorios,
        Integer banheiros,
        Integer suites,
        Integer metragem,
        BigDecimal valorAluguelSug,
        String obs
) {}
