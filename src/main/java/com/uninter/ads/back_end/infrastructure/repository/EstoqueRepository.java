package com.uninter.ads.back_end.infrastructure.repository;

import com.uninter.ads.back_end.domain.entity.Estoque;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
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


    /**
     * findCardapioPorUnidade
     *  [requisito obrigatório] 
     *  Pega o produto por unidade
     * @param unidadeId
     * @return List<Estoque>
     */
    @Query("SELECT e FROM Estoque e JOIN FETCH e.produto p JOIN FETCH e.unidade u WHERE e.unidade.id = :unidadeId AND e.quantidade > 0 AND p.disponivel = true")
    List<Estoque> findCardapioPorUnidade(@Param("unidadeId") Long unidadeId);
}
