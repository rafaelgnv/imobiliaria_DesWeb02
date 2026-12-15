package com.example.imobiliaria.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.Set;

public record AtualizarPerfisRequestDTO(
        @NotEmpty(message = "Informe pelo menos um perfil")
        Set<String> perfis
) {}
