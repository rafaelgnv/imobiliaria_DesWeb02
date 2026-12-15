package com.example.imobiliaria.repository;

import com.example.imobiliaria.model.Locacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LocacaoRepository extends JpaRepository<Locacao, Integer> {

    List<Locacao> findByInquilinoId(Integer inquilinoId);

    @Query("""
            SELECT COUNT(l) > 0
            FROM Locacao l
            WHERE l.imovel.id = :imovelId
              AND l.ativo = true
              AND l.dataInicio < :dataFim
              AND (l.dataFim IS NULL OR l.dataFim > :dataInicio)
            """)
    boolean existeConflitoPeriodo(
            @Param("imovelId") Integer imovelId,
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim
    );

    @Query("""
            SELECT COUNT(l) > 0
            FROM Locacao l
            WHERE l.imovel.id = :imovelId
              AND l.ativo = true
              AND l.id <> :locacaoId
              AND l.dataInicio < :dataFim
              AND (l.dataFim IS NULL OR l.dataFim > :dataInicio)
            """)
    boolean existeConflitoPeriodoIgnorandoId(
            @Param("imovelId") Integer imovelId,
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim,
            @Param("locacaoId") Integer locacaoId
    );

    @Query("""
            SELECT COUNT(l) > 0
            FROM Locacao l
            WHERE l.imovel.id = :imovelId
              AND (l.ativo = true OR l.dataInicio > :hoje OR l.dataFim >= :hoje)
            """)
    boolean existeLocacaoAtivaOuFutura(
            @Param("imovelId") Integer imovelId,
            @Param("hoje") LocalDate hoje
    );
}
