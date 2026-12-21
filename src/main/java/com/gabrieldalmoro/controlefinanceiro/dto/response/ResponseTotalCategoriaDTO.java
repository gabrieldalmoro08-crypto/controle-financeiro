package com.gabrieldalmoro.controlefinanceiro.dto.response;

import java.math.BigDecimal;

public record ResponseTotalCategoriaDTO(
        Long categoriaId,
        String descricao,
        BigDecimal total
){}