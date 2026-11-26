package com.uninter.ads.back_end.api.dto;

import com.uninter.ads.back_end.domain.enums.MovimentacaoEstoqueEnum;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record MovimentacaoEstoqueRequestDTO(
        @NotNull(message = "O ID do produto é obrigatório") Long produtoId,
        @NotNull(message = "O ID da unidade é obrigatório") Long unidadeId,
        @NotNull(message = "A quantidade é obrigatória") @Min(1) Integer quantidade,
        @NotNull(message = "O tipo de movimentação é obrigatório['ENTRADA' ou 'SAIDA']") MovimentacaoEstoqueEnum tipo
) {}
