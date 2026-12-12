package com.gabrieldalmoro.controlefinanceiro.dto.response;

import com.gabrieldalmoro.controlefinanceiro.model.enums.PeriodoMeta;
import com.gabrieldalmoro.controlefinanceiro.model.enums.SituacaoMeta;
import com.gabrieldalmoro.controlefinanceiro.model.enums.StatusMeta;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ResponseMetaDTO(

        Long id,
        String descricao,
        PeriodoMeta periodo,
        BigDecimal valorLimite,
        LocalDate dataInicio,
        LocalDate dataFim,
        StatusMeta status,
        SituacaoMeta situacao,
        Long categoriaId,
        String categoriaDescricao
) {}