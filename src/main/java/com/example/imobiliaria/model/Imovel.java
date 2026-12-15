package com.example.imobiliaria.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "imoveis")
public class Imovel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "tipo_imovel", nullable = false, length = 50)
    private String tipoImovel;

    @Column(nullable = false)
    private String endereco;

    @Column(nullable = false, length = 100)
    private String cidade;

    @Column(nullable = false, length = 10)
    private String cep;

    private Integer dormitorios;

    private Integer banheiros;

    private Integer suites;

    private Integer metragem;

    @Column(name = "valor_aluguel_sug", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorAluguelSug;

    @Column(columnDefinition = "TEXT")
    private String obs;
}
