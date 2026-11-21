package com.uninter.ads.back_end.api.dto;

import com.uninter.ads.back_end.domain.enums.CanalPedidoEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;


/**
 * PedidoRequestDTO
 * 
 * Este DTO é usado para receber os dados do pedido enviado pelo cliente. Ou seja, é o que é API recebe do cliente. 
 * @param clienteId
 * @param unidadeId
 * @param canalPedido
 * @param itens
 */
public record PedidoRequestDTO(
        @NotNull(message = "O ID do cliente é obrigatório") Long clienteId,
        @NotNull(message = "O ID da unidade é obrigatório") Long unidadeId,
        @NotNull(message = "O canal do pedido é obrigatório") CanalPedidoEnum canalPedido,
        @NotEmpty(message = "O pedido deve ter pelo menos um item") List<ItemPedidoRequestDTO> itens
) {
    // 
}