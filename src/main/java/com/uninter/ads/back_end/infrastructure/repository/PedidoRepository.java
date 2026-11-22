package com.uninter.ads.back_end.infrastructure.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uninter.ads.back_end.domain.entity.Pedido;
import com.uninter.ads.back_end.domain.enums.CanalPedidoEnum;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
	
    // Carrega o Pedido junto com o Cliente e a lista de Itens (e o Produto dentro de cada item)
    @EntityGraph(attributePaths = {"cliente", "itens", "itens.produto"})    
    Optional<Pedido> findWithItensById(Long id); // Nome diferente para não conflitar com "findById" (o "findById" é padrão do JpaRepository [que já existe por herança e é Lazy])

    // O Spring vai gerar a query: SELECT * FROM pedido WHERE canal_pedido = ?
    List<Pedido> findByCanalPedido(CanalPedidoEnum canalPedido);
}
