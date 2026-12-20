package com.gabrieldalmoro.controlefinanceiro.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ResponseResumoPeriodoDTO(

        LocalDate inicio,
        LocalDate fim,
        BigDecimal totalReceitas,
        BigDecimal totalDespesas,
        BigDecimal saldo
){}
