package com.uninter.ads.back_end.api.dto;

import java.math.BigDecimal;

import com.uninter.ads.back_end.domain.entity.Estoque;

/**
 * CardapioResponseDTO
 *  vem da entidade 'Estoque'
 * @param unidadeId
 * @param nomeUnidade
 * @param produtoId
 * @param nomeProduto
 * @param preco
 * @param quantidadeDisponivel
 */
public record CardapioResponseDTO(
        Long unidadeId,
        String nomeUnidade,
        Long produtoId,
        String nomeProduto,
        BigDecimal preco,
        Integer quantidadeDisponivel
) {

    /**
     * Converte uma entidade Estoque em um DTO CardapioResponseDTO.
     * @param estoque
     * @return
     */
    public static CardapioResponseDTO fromEntity(Estoque estoque) {
        return new CardapioResponseDTO(
                estoque.getUnidade().getId(),
                estoque.getUnidade().getNome(),
                estoque.getProduto().getId(),
                estoque.getProduto().getNome(),
                estoque.getProduto().getPreco(),
                estoque.getQuantidade()
        );
    }
}
