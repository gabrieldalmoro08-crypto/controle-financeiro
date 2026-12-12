package com.gabrieldalmoro.controlefinanceiro.repository;

import com.gabrieldalmoro.controlefinanceiro.model.Meta;
import com.gabrieldalmoro.controlefinanceiro.model.enums.StatusMeta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MetaRepository extends JpaRepository<Meta, Long> {

    @Query("""
            SELECT COUNT(m) > 0 FROM Meta m
            WHERE m.usuario.id = :usuarioId
                AND m.categoria.id = :categoriaId
                AND m.status = :status
                AND m.dataInicio <= :fim
                AND m.dataFim >= :inicio            
    """)
    boolean existeSobreposicao(@Param("usuarioId") Long usuarioId,
                               @Param("categoriaId") Long categoriaId,
                               @Param("status")StatusMeta status,
                               @Param("inicio")LocalDate inicio,
                               @Param("fim") LocalDate fim);


    Optional<Meta> findByIdAndUsuarioId(Long id, Long usuarioId);

    @Query("""
        SELECT COUNT(m) > 0 FROM Meta m
        WHERE m.usuario.id = :usuarioId
          AND m.categoria.id = :categoriaId
          AND m.status = :status
          AND m.dataInicio <= :fim
          AND m.dataFim >= :inicio
          AND m.id <> :metaIdIgnorada
        """)
    boolean existeSobreposicaoIgnorando(@Param("usuarioId") Long usuarioId,
                                        @Param("categoriaId") Long categoriaId,
                                        @Param("status") StatusMeta status,
                                        @Param("inicio") LocalDate inicio,
                                        @Param("fim") LocalDate fim,
                                        @Param("metaIdIgnorada") Long metaIdIgnorada);

    List<Meta> findByUsuarioId(Long usuarioId);

}
