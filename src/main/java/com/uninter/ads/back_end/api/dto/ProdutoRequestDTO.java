package com.uninter.ads.back_end.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

import com.uninter.ads.back_end.domain.entity.Produto;

/**
 * ProdutoRequestDTO
 * 
 * Este DTO é usado para receber os dados do produto do cliente ao criar ou atualizar um produto.
 * [Request do produto] O que a API recebe (JSON) para criar ou atualizar um produto. Ou seja, é o que a API irá receber do cliente.
 *
 * @param nome
 * @param preco
 * @param disponivel
 */
public record ProdutoRequestDTO(
        @NotBlank(message = "O nome do produto é obrigatório") String nome,
        @NotNull(message = "O preço é obrigatório") @DecimalMin(value = "0.01") BigDecimal preco,
        @NotNull(message = "A disponibilidade é obrigatória") Boolean disponivel
) 
    {
        
        /**
         * toEntity (ProdutoRequestDTO -> Produto)
         * 
         * Converte este DTO para a entidade Produto. 
         * Abordagem "clean code": o DTO sabe como se converter para a entidade, e a entidade sabe como se converter para o DTO.
         * @return
         */
        public Produto toEntity() {
          Produto p = new Produto();
          p.setNome(this.nome);
          p.setPreco(this.preco);
          p.setDisponivel(this.disponivel);
          return p;
        }
}
