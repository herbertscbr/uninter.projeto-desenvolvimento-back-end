package com.uninter.ads.back_end.api.dto;

import java.math.BigDecimal;

import com.uninter.ads.back_end.domain.entity.Produto;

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
     // Converte a Entidade para o DTO
    public static ProdutoResponseDTO fromEntity(Produto produto) {
        return new ProdutoResponseDTO(
                produto.getId(),
                produto.getNome(),
                produto.getPreco(),
                produto.getDisponivel()
        );
    }
}