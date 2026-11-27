package com.uninter.ads.back_end.application.service;

import com.uninter.ads.back_end.domain.entity.Estoque;
import com.uninter.ads.back_end.domain.entity.Produto;
import com.uninter.ads.back_end.domain.entity.Unidade;
import com.uninter.ads.back_end.domain.enums.MovimentacaoEstoqueEnum;
import com.uninter.ads.back_end.infrastructure.repository.EstoqueRepository;
import com.uninter.ads.back_end.infrastructure.repository.ProdutoRepository;
import com.uninter.ads.back_end.infrastructure.repository.UnidadeRepository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/*
 * EstoqueService
 * não estende GenericService, pois não precisa de operações CRUD completas, apenas registrar logs.
 */
@Service
@Transactional
public class EstoqueService { // Não estende GenericService. Proposital

    @Autowired private EstoqueRepository estoqueRepository;
    @Autowired private ProdutoRepository produtoRepository;
    @Autowired private UnidadeRepository unidadeRepository;

    /**
     * movimentarEstoque
     * 
     * @param produtoId
     * @param unidadeId
     * @param quantidade
     * @param tipo
     * @return Estoque
     */
    public Estoque movimentarEstoque(Long produtoId, Long unidadeId, Integer quantidade, MovimentacaoEstoqueEnum tipo/*String tipo*/) {
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
                
        Unidade unidade = unidadeRepository.findById(unidadeId)
                .orElseThrow(() -> new RuntimeException("Unidade não encontrada"));

        // Busca o estoque atual ou cria um novo se não existir (orElseGet)
        Estoque estoque = estoqueRepository.findByProdutoIdAndUnidadeId(produtoId, unidadeId)
                .orElseGet(() -> { // cria um novo (e retorna), pois não encontrou
                    Estoque novo = new Estoque();
                    novo.setProduto(produto);
                    novo.setUnidade(unidade);
                    novo.setQuantidade(0);
                    return novo;
                });

        // Regra de entrada ou saída
        if (tipo == MovimentacaoEstoqueEnum.ENTRADA ) { // refatorado: "ENTRADA".equalsIgnoreCase(tipo) OU EstoqueEnum.ENTRADA.toString().equalsIgnoreCase(tipo). 
            estoque.setQuantidade(estoque.getQuantidade() + quantidade); // pega a quantidade atual e soma 1
        } else if (tipo == MovimentacaoEstoqueEnum.SAIDA) {
            if (estoque.getQuantidade() < quantidade) {
                throw new RuntimeException("Estoque insuficiente para saída.");
            }
            estoque.setQuantidade(estoque.getQuantidade() - quantidade); // pega a quantidade atual e diminui 1
        } else {
            // mantido por questão de boa prática, mas não chegaria aqui pois devolveria exceção antes
            throw new RuntimeException("Tipo de movimentação inválido. Use 'ENTRADA' ou 'SAIDA'.");
        }

        return estoqueRepository.save(estoque);
    }

    

    /**
     * buscarCardapio
     * @param unidadeId
     * @return List<Estoque>
     */
    public List<Estoque> buscarCardapioPorUnidade(Long unidadeId) {
        return estoqueRepository.findCardapioPorUnidade(unidadeId);
    }
}
