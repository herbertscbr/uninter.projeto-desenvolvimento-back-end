package com.uninter.ads.back_end.infrastructure.repository;

import com.uninter.ads.back_end.domain.entity.Estoque;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EstoqueRepository extends JpaRepository<Estoque, Long> {
    
    /* "Query Methods" ou "Derived Query Methods" do Spring: 
      // https://spring.io/guides/gs/accessing-data-jpa
      // https://docs.spring.io/spring-data/commons/reference/repositories/query-methods.html
      // https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html
    */


    /**
     * findByProdutoIdAndUnidadeId
     * Busca o estoque de um produto específico em uma unidade específica.
     * @param produtoId ID do produto
     * @param unidadeId ID da unidade
     * @return Optional contendo o Estoque se encontrado, ou vazio se não encontrado
     */
    Optional<Estoque> findByProdutoIdAndUnidadeId(Long produtoId, Long unidadeId);
}
