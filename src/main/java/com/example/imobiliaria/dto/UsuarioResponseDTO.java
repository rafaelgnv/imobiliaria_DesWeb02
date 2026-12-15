package com.example.imobiliaria.dto;

import java.util.Set;

public record UsuarioResponseDTO(
        Integer id,
        String username,
        Boolean ativo,
        Integer clienteId,
        String nomeCliente,
        Set<String> perfis
) {}
