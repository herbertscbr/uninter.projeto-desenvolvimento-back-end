package com.uninter.ads.back_end.application.service;


import com.uninter.ads.back_end.api.dto.ItemPedidoRequestDTO;
import com.uninter.ads.back_end.api.dto.PedidoRequestDTO;
import com.uninter.ads.back_end.domain.entity.Pedido;
import com.uninter.ads.back_end.domain.entity.ItemPedido;
//  entidades
import com.uninter.ads.back_end.domain.entity.Usuario;
import com.uninter.ads.back_end.domain.entity.Unidade;
import com.uninter.ads.back_end.domain.entity.Pagamento;
import com.uninter.ads.back_end.domain.entity.Produto;
import com.uninter.ads.back_end.domain.enums.CanalPedidoEnum;
// enums
import com.uninter.ads.back_end.domain.enums.StatusPagamentoEnum;
import com.uninter.ads.back_end.domain.enums.StatusPedidoEnum;

import com.uninter.ads.back_end.infrastructure.integration.MockPagamentoService;
import com.uninter.ads.back_end.infrastructure.repository.*;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 
 * classe PedidoService
 * responsável por coordenar o processo, enquanto a entidade Pedido executa comportamentos próprios do pedido.
 */
@Service
@Transactional
public class PedidoService extends GenericService<Pedido, Long> {

    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private UnidadeRepository unidadeRepository;
    @Autowired private ProdutoRepository produtoRepository;
    @Autowired private PagamentoRepository pagamentoRepository;
    @Autowired private MockPagamentoService mockPagamentoService;
    @Autowired private PedidoRepository pedidoRepository;

    @Autowired
    public PedidoService(JpaRepository<Pedido, Long> repository) {
        super(repository);
    }

    // Método principal que orquestra a criação do pedido
    public Pedido criarPedido(PedidoRequestDTO dto) {
        
        // 1. Busca as entidades básicas OU lança exceção se não encontradas
        Usuario cliente = usuarioRepository.findById(dto.clienteId())
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));
                
        Unidade unidade = unidadeRepository.findById(dto.unidadeId())
                .orElseThrow(() -> new RuntimeException("Unidade não encontrada"));

        // 2. Instancia o Pedido e define os dados básicos
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setUnidade(unidade);
        pedido.setCanalPedido(dto.canalPedido());

        // 3. Processa os itens do pedido
        for (ItemPedidoRequestDTO itemDto : dto.itens()) {
            Produto produto = produtoRepository.findById(itemDto.produtoId())
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + itemDto.produtoId()));

            // Validação de disponibilidade
            if (Boolean.FALSE.equals(produto.getDisponivel())) {
                throw new RuntimeException("Produto indisponível: " + produto.getNome());
            }

            ItemPedido item = new ItemPedido();
            item.setProduto(produto);
            item.setQuantidade(itemDto.quantidade());  // quantidade vem do pedido do cliente
            item.setPrecoUnitario(produto.getPreco()); // Pega o preço direto do banco por segurança

            // O método adicionarItem já calcula o valorTotal do pedido
            pedido.adicionarItem(item);
        }

        // 4. Integração com o Mock de Pagamento
        boolean pagamentoAprovado = mockPagamentoService.processarPagamento(pedido.getValorTotal());

        // 5. Registra o Pagamento e atualiza o status do Pedido
        Pagamento pagamento = new Pagamento();
        pagamento.setPedido(pedido);
        
        if (pagamentoAprovado) {
            pedido.setStatus(StatusPedidoEnum.PAGO);
            pagamento.setStatus(StatusPagamentoEnum.APROVADO);
            pagamento.setTransacaoId("TX-" + System.currentTimeMillis()); // Simula ID de transação
        } else {
            pedido.setStatus(StatusPedidoEnum.CANCELADO);
            pagamento.setStatus(StatusPagamentoEnum.RECUSADO);
        }
        
        pagamentoRepository.save(pagamento);

        // 6. Salva o pedido (o cascade no Pedido salva os Itens automaticamente)
        return repository.save(pedido);
    }

    
    
    public List<Pedido> findAll(CanalPedidoEnum canalPedido) {
        if (canalPedido == null) {
            return super.findAll();
        }
        return pedidoRepository.findByCanalPedido(canalPedido);
    }


    // Outros endpoints (findAll, findById, etc) dá pra colocar usando o pedidoService genérico.
}
