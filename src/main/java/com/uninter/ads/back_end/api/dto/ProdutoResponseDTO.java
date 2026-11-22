package com.uninter.ads.back_end.api.dto;

import java.math.BigDecimal;

/**
 * ProdutoResponseDTO
 
 * Este DTO é usado para enviar os dados do produto para o cliente ao criar ou atualizar um produto.  
 * 
 * @param id
 * @param nome
 * @param preco
 * @param disponivel
 */
public record ProdutoResponseDTO(
        Long id,
        String nome,
        BigDecimal preco,
        Boolean disponivel
) {
    // .. 
}