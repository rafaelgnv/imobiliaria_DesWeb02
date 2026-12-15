package com.example.imobiliaria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UsuarioRequestDTO(
        @NotBlank(message = "O username é obrigatório")
        @Size(min = 3, max = 100, message = "O username deve ter entre 3 e 100 caracteres")
        String username,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 6, max = 100, message = "A senha deve ter no mínimo 6 caracteres")
        String senha,

        Boolean ativo,

        Integer clienteId,

        @NotEmpty(message = "Informe pelo menos um perfil para o usuário")
        Set<String> perfis
) {}
