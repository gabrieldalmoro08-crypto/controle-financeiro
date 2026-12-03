package com.gabrieldalmoro.controlefinanceiro.dto.response;

import com.gabrieldalmoro.controlefinanceiro.model.enums.StatusTransacao;
import com.gabrieldalmoro.controlefinanceiro.model.enums.TipoCategoria;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ResponseTransacaoDTO(

        Long id,
        String descricao,
        BigDecimal valor,
        LocalDate data,
        StatusTransacao status,
        Long categoria_id,
        String categoriaDescricao,
        TipoCategoria tipo
) {}
