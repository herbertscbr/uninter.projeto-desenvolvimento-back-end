package com.uninter.ads.back_end.api.dto;




/**
 * PedidoResponseDTO
 * 
 * Este DTO é usado para enviar os dados do pedido de volta para o cliente após a criação do pedido.
 * [Response do pedido] O que a API devolve (JSON) após a criação. Ou seja, é que a API irá retornar
 *  
 * @param pedidoId
 * @param status
 * @param canalPedido
 * @param valorTotal
 */
public record PedidoResponseDTO(
        Long pedidoId,
        String status,
        String canalPedido,
        java.math.BigDecimal valorTotal
) {
    // 
}