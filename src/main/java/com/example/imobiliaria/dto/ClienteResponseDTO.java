package com.example.imobiliaria.dto;

import java.time.LocalDate;

public record ClienteResponseDTO(
        Integer id,
        String nomeCliente,
        String cpf,
        String telefone,
        String email,
        LocalDate dtNascimento
) {}
