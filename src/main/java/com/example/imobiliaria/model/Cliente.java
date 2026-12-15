package com.example.imobiliaria.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "O nome do cliente é obrigatório")
    @Size(max = 255)
    @Column(name = "nome_cliente", nullable = false)
    private String nomeCliente;

    @NotBlank(message = "O CPF é obrigatório")
    @Size(min = 11, max = 11, message = "O CPF deve conter exatamente 11 dígitos")
    @Column(nullable = false, unique = true, length = 11)
    private String cpf;

    @Size(max = 12, message = "Telefone deve ter no máximo 12 caracteres")
    @Column(length = 12)
    private String telefone;

    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "Formato de e-mail inválido")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String email;

    @Past(message = "A data de nascimento deve estar no passado")
    @Column(name = "dt_nascimento")
    private LocalDate dtNascimento;
}
