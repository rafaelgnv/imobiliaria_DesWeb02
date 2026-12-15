package com.example.imobiliaria.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record LocacaoDTO(
        Integer id,

        @NotNull(message = "O ID do imóvel é obrigatório")
        Integer imovelId,

        @NotNull(message = "O ID do inquilino (cliente) é obrigatório")
        Integer inquilinoId,

        @NotNull(message = "O status ativo é obrigatório")
        Boolean ativo,

        @NotNull(message = "A data de início é obrigatória")
        LocalDate dataInicio,

        @NotNull(message = "A data de fim é obrigatória")
        LocalDate dataFim,

        @NotNull(message = "O dia de vencimento é obrigatório")
        @Min(value = 1, message = "O dia de vencimento mínimo é 1")
        @Max(value = 31, message = "O dia de vencimento máximo é 31")
        Integer diaVencimento,

        @DecimalMin(value = "0.0", message = "O percentual de multa não pode ser negativo")
        BigDecimal percMulta,

        BigDecimal valorAluguel,

        String obs
) {}
