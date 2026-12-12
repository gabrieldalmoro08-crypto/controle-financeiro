package com.gabrieldalmoro.controlefinanceiro.dto.request;

import com.gabrieldalmoro.controlefinanceiro.model.enums.PeriodoMeta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RequestMetaDTO(

        @NotBlank(message = "A descrição da meta é obrigatória")
        @Size(max = 100, message = "A descrição deve ter no máximo 100 caracteres")
        String descricao,

        @NotBlank(message = "O período da meta é obrigatório")
        PeriodoMeta periodo,

        @NotNull(message = "O valor limite da meta é obrigatório")
        @Positive(message = "O valor limite tem que ser positivo")
        BigDecimal valorLimite,

        @NotNull(message = "A data de início da meta é obrigatória")
        LocalDate dataInicio,

        @NotNull(message = "O id da categoria é obrigatório")
        Long categoriaId

){}
