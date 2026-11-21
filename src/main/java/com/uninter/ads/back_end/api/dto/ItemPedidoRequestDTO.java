package com.uninter.ads.back_end.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// [DTO's para não expor a entidade Pedido diretamente no Controller]

/**
 * ItemPedidoRequestDTO
 * 
 * Este DTO é usado para receber os dados do Item do Pedido enviado pelo cliente.
 * Ele contém o ID do produto e a quantidade desejada. 
 * O preço e o total não são enviados pelo cliente, pois o servidor que vai calcular.
 * 
 * @param produtoId
 * @param quantidade
 */
public record ItemPedidoRequestDTO(
        @NotNull(message = "O ID do produto é obrigatório") Long produtoId,
        @NotNull(message = "A quantidade é obrigatória") @Min(value = 1, message = "A quantidade mínima é 1") Integer quantidade
) {

}