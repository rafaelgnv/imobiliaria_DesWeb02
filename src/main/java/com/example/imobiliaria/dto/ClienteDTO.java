package com.example.imobiliaria.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ClienteDTO(
        Integer id,

        @NotBlank(message = "O nome do cliente é obrigatório")
        @Size(max = 255)
        String nomeCliente,

        @NotBlank(message = "O CPF é obrigatório")
        @Size(min = 11, max = 11, message = "O CPF deve conter exatamente 11 dígitos")
        String cpf,

        @Size(max = 12, message = "Telefone deve ter no máximo 12 caracteres")
        String telefone,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "Formato de e-mail inválido")
        @Size(max = 100)
        String email,

        @Past(message = "A data de nascimento deve estar no passado")
        LocalDate dtNascimento
) {}
