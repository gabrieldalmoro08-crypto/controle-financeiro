package com.gabrieldalmoro.controlefinanceiro.dto.response;

import com.gabrieldalmoro.controlefinanceiro.model.enums.NivelConsumo;

import java.math.BigDecimal;

public record ResponseConsumoMetaDTO(

        Long metaId,

        BigDecimal valorLimite,

        BigDecimal valorGasto,

        BigDecimal valorRestante,

        BigDecimal percentualConsumido,

        NivelConsumo nivel

) {}
