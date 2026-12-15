package com.example.imobiliaria.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ImovelDTO(
        Integer id,

        @NotBlank(message = "O tipo do imóvel é obrigatório")
        @Size(max = 50, message = "O tipo do imóvel deve ter no máximo 50 caracteres")
        String tipoImovel,

        @NotBlank(message = "O endereço é obrigatório")
        @Size(max = 255)
        String endereco,

        @NotBlank(message = "A cidade é obrigatória")
        @Size(max = 100, message = "A cidade deve ter no máximo 100 caracteres")
        String cidade,

        @NotBlank(message = "O CEP é obrigatório")
        @Size(max = 10, message = "O CEP deve ter no máximo 10 caracteres")
        String cep,

        @Min(value = 0, message = "Dormitórios não pode ser negativo")
        Integer dormitorios,

        @Min(value = 0, message = "Banheiros não pode ser negativo")
        Integer banheiros,

        @Min(value = 0, message = "Suítes não pode ser negativo")
        Integer suites,

        @Positive(message = "A metragem deve ser maior que zero")
        Integer metragem,

        @NotNull(message = "O valor da diária é obrigatório")
        @Positive(message = "O valor da diária deve ser positivo")
        BigDecimal valorAluguelSug,

        String obs
) {}
