package com.gabrieldalmoro.controlefinanceiro.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record ResponseRelatorioCompletoDTO(

        List<ResponseTotalCategoriaDTO> lista,
        BigDecimal total
){}
