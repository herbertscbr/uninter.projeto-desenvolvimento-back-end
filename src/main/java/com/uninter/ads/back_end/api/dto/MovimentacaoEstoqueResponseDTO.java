package com.uninter.ads.back_end.api.dto;

import com.uninter.ads.back_end.domain.entity.Estoque;

public record MovimentacaoEstoqueResponseDTO(
        Long    idEstoque,
        Long    produtoId,
        Long    unidadeId,
        Integer quantidadeAtual,
        String  mensagem
) {
    public static MovimentacaoEstoqueResponseDTO fromEntity(Estoque estoque) {
        return new MovimentacaoEstoqueResponseDTO(
                estoque.getId(),
                estoque.getProduto().getId(),
                estoque.getUnidade().getId(),
                estoque.getQuantidade(),
                "Estoque movimentado com sucesso"
        );
    }
}
