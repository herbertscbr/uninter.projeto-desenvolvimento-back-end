package com.uninter.ads.back_end.api.dto;

import com.uninter.ads.back_end.domain.enums.StatusPedidoEnum;
import jakarta.validation.constraints.NotNull;

public record PedidoRequestDTOAtualizaStatus(
        @NotNull(message = "O novo status é obrigatório")
        StatusPedidoEnum novoStatus
) {
    // ..
}