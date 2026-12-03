package com.gabrieldalmoro.controlefinanceiro.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestAtualizarCategoriaDTO(

        @NotBlank(message = "A descrição é obrigatória!")
        @Size(max = 100, message = "A descrição deve ter no máximo 100 caracteres")
        String descricao
) {}