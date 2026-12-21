package com.gabrieldalmoro.controlefinanceiro.repository;

import com.gabrieldalmoro.controlefinanceiro.dto.response.ResponseTotalCategoriaDTO;
import com.gabrieldalmoro.controlefinanceiro.model.Transacao;
import com.gabrieldalmoro.controlefinanceiro.model.enums.StatusTransacao;
import com.gabrieldalmoro.controlefinanceiro.model.enums.TipoCategoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    List<Transacao> findByUsuarioId(Long usuarioId);

    Optional<Transacao> findByUsuarioIdAndId(Long usuarioId, Long Id);

    @Query("""
        SELECT COALESCE(SUM(t.valor), 0) FROM Transacao t
        WHERE t.usuario.id = :usuarioId
          AND t.categoria.id = :categoriaId
          AND t.status = :status
          AND t.data >= :inicio
          AND t.data <= :fim
        """)
    BigDecimal somaPorCategoria(@Param("usuarioId") Long usuarioId,
                                @Param("categoriaId") Long categoriaId,
                                @Param("status") StatusTransacao status,
                                @Param("inicio") LocalDate inicio,
                                @Param("fim") LocalDate fim);

    @Query("""
        SELECT COALESCE(SUM(t.valor), 0) FROM Transacao t
        WHERE t.usuario.id = :usuarioId
          AND t.status = :status
          AND t.categoria.tipo = :tipo
          AND t.data >= :inicio
          AND t.data <= :fim
        """)
    BigDecimal resumoPeriodo(@Param("usuarioId") Long usuarioId,
                                @Param("status") StatusTransacao status,
                                @Param("tipo") TipoCategoria tipo,
                                @Param("inicio") LocalDate inicio,
                                @Param("fim") LocalDate fim);

    @Query("""
    SELECT new com.gabrieldalmoro.controlefinanceiro.dto.response.ResponseTotalCategoriaDTO(
             c.id, c.descricao, SUM(t.valor))
    FROM Transacao t JOIN t.categoria c
    WHERE t.usuario.id = :usuarioId
      AND t.status = :status
      AND c.tipo = :tipo
      AND t.data >= :inicio
      AND t.data <= :fim
    GROUP BY c.id, c.descricao
    ORDER BY SUM(t.valor) DESC
    """)
    List<ResponseTotalCategoriaDTO> totalPorCategoria(@Param("usuarioId") Long usuarioId,
                                                      @Param("status") StatusTransacao status,
                                                      @Param("tipo") TipoCategoria tipo,
                                                      @Param("inicio") LocalDate inicio,
                                                      @Param("fim") LocalDate fim);
}
