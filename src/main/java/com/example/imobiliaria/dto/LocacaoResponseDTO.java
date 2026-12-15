package com.example.imobiliaria.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LocacaoResponseDTO(
        Integer id,
        Integer imovelId,
        String tipoImovel,
        String enderecoImovel,
        Integer inquilinoId,
        String nomeInquilino,
        Boolean ativo,
        LocalDate dataInicio,
        LocalDate dataFim,
        Integer diaVencimento,
        BigDecimal percMulta,
        BigDecimal valorAluguel,
        String obs
) {}
