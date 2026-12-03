package com.gabrieldalmoro.controlefinanceiro.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RequestTransacaoDTO(

        @NotBlank(message = "A descrição da transação é obrigatória")
        @Size(max = 100, message = "A descricao deve ter no máximo 100 caracteres")
        String descricao,

        @NotNull(message = "O valor da transação é obrigatório")
        @Positive(message = "O valor tem que ser positivo")
        BigDecimal valor,

        @NotNull(message = "A data da transação é obrigatória")
        LocalDate data,

        @NotNull(message = "O id da categoria é obrigatório")
        Long categoria_id
){}
