package com.uninter.ads.back_end.application.service;


import com.uninter.ads.back_end.api.dto.ItemPedidoRequestDTO;
import com.uninter.ads.back_end.api.dto.PedidoRequestDTO;
import com.uninter.ads.back_end.domain.entity.Pedido;
import com.uninter.ads.back_end.domain.entity.Estoque;
import com.uninter.ads.back_end.domain.entity.ItemPedido;
//  entidades
import com.uninter.ads.back_end.domain.entity.Usuario;
import com.uninter.ads.back_end.domain.entity.Unidade;
import com.uninter.ads.back_end.domain.entity.Pagamento;
import com.uninter.ads.back_end.domain.entity.Produto;
import com.uninter.ads.back_end.domain.enums.CanalPedidoEnum;
import com.uninter.ads.back_end.domain.enums.LogAuditoriaEnum;
// enums
import com.uninter.ads.back_end.domain.enums.StatusPagamentoEnum;
import com.uninter.ads.back_end.domain.enums.StatusPedidoEnum;

import com.uninter.ads.back_end.infrastructure.integration.MockPagamentoService;
import com.uninter.ads.back_end.infrastructure.repository.*;

import java.math.BigDecimal;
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
    @Autowired private LogAuditoriaService logAuditoriaService;
    
    @Autowired
    private EstoqueRepository estoqueRepository; 

    @Autowired
    public PedidoService(JpaRepository<Pedido, Long> repository) {
        super(repository);
    }

    
    /**
     * criarPedido
     * Como não é uma crud simples, optou-se por criar um método com um nome diferente de 'create'
     * Cria um novo pedido com base nos dados fornecidos no DTO.
     * Este método realiza as seguintes etapas:
     *   1. Busca as entidades básicas (Cliente, Unidade) ou lança exceção se não encontradas.
     *   2. Instancia o Pedido e define os dados básicos.
     *   3. Processa os itens do pedido, buscando cada produto e validando sua disponibilidade.
     *   4. Integração com o Mock de Pagamento para processar o pagamento.
     *   5. Registra o Pagamento e atualiza o status do Pedido.
     *   6. Salva o Pedido no banco de dados.
     *   7. Salva o Pagamento no banco de dados.
     *   8. Retorna o pedido salvo.
     *  exemplo JSON de Pedido:
     *   {
     *       "clienteId": 2,
     *       "unidadeId": 2,
     *       "canalPedido": "TOTEM",
     *       "itens": [ // -> correspondendte ao DTO ItemPedidoRequestDTO
     *           { "produtoId": 2, "quantidade": 1 },
     *           { "produtoId": 3, "quantidade": 1 }
     *       ]
     *  }
     * @param PedidoRequestDTO
     * @return
     */
    public Pedido criarPedido(PedidoRequestDTO dto) {
        
        // 1. Busca as entidades básicas OU lança exceção se não encontradas
        Usuario cliente = usuarioRepository.findById(dto.clienteId())
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));
                
        Unidade unidade = unidadeRepository.findById(dto.unidadeId())
                .orElseThrow(() -> new RuntimeException("Unidade não encontrada"));

        // 2. Instancia o Pedido e define os dados básicos
        Pedido pedido = new Pedido();// Cria um novo pedido - relação "um para muitos" com ItemPedido
        pedido.setCliente(cliente);
        pedido.setUnidade(unidade);
        pedido.setCanalPedido(dto.canalPedido());

        // 3. Processa os itens do pedido - itens estão representados em 'ItemPedidoRequestDTO')
        for (ItemPedidoRequestDTO itemDto : dto.itens()) { // o json terá que ter um campo chamado "itens" que é uma lista de objetos ItemPedidoRequestDTO.
            // Itera  o item do Pedido buscando cada produto ou lança exceção se não encontrado
            Produto produto = produtoRepository.findById(itemDto.produtoId())
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + itemDto.produtoId()));

            // Validação de disponibilidade
            if (Boolean.FALSE.equals(produto.getDisponivel())) {
                throw new RuntimeException("Produto indisponível: " + produto.getNome());
            }


             // --- INÍCIO DA NOVA LÓGICA DE ESTOQUE ---
            Estoque estoque = estoqueRepository.findByProdutoIdAndUnidadeId(produto.getId(), unidade.getId())
                    .orElseThrow(() -> new RuntimeException(
                                         String.format("O produto '%s' (id '%s') não possui estoque cadastrado na unidade '%s'. Para cadastrar, use o recurso '/api/estoques/movimentar' ",
                                         produto.getNome(), produto.getId(), unidade.getNome() )
                                ));

            if (estoque.getQuantidade() < itemDto.quantidade()) {
                throw new RuntimeException(
                     String.format("Estoque insuficiente para o produto: '%s' (id: %d). Disponível em estoque: %s",
                                     produto.getNome(), produto.getId(), estoque.getQuantidade())
                );
                
            }

            // Dá baixa no estoque e salva (o @Transactional garante que se der erro depois, isso é desfeito)
            estoque.setQuantidade(estoque.getQuantidade() - itemDto.quantidade());
            estoqueRepository.save(estoque);
            // --- FIM DA NOVA LÓGICA DE ESTOQUE ---


            ItemPedido item = new ItemPedido();
            item.setProduto(produto);
            item.setQuantidade(itemDto.quantidade());  // quantidade vem do pedido do cliente
            item.setPrecoUnitario(produto.getPreco()); // Pega o preço direto do banco por segurança

            // O método adicionarItem já calcula o valorTotal do pedido
            pedido.adicionarItem(item);
        }

        // 4. Integração com o Mock de Pagamento - 
        //   foi colocado um valor de R$ 1000 mil no mock para facilitar os testes. 
        //   pra cair em um problema de pagamento, precisa ter em estoque, porém, nmão pode ser mais do que 1000 reais
        boolean pagamentoAprovado = mockPagamentoService.processarPagamento(pedido.getValorTotal());


        // 5. Se o pagamento for recusado, lança exceção (o @Transactional desfaz o estoque)
        if (!pagamentoAprovado) {
            throw new RuntimeException("Pagamento recusado pelo gateway. O pedido não foi finalizado e o estoque foi revertido.");
        }

        // 6. Se chegou aqui, o pagamento foi APROVADO. Foi retirado o IF do pagamentoAprovado
        // Salva o Pagamento e atualiza o status do Pedido
        Pagamento pagamento = new Pagamento();
        pagamento.setPedido(pedido);
        
        //if (pagamentoAprovado) {
         pedido.setStatus(StatusPedidoEnum.PAGO);
         pagamento.setStatus(StatusPagamentoEnum.APROVADO);
         pagamento.setTransacaoId("TX-" + System.currentTimeMillis()); // Simula ID de transação
        /*} else {
            pedido.setStatus(StatusPedidoEnum.CANCELADO);
            pagamento.setStatus(StatusPagamentoEnum.RECUSADO);
            // SE O PAGAMENTO FOR RECUSADO???? PRECISARIA DEVOLVER O ESTOQUE! (Foi resolvido com o passo 5, lançando exceção, o que ocasiona o Rollback.)
        }*/
                

        // 7: Salva o PEDIDO primeiro (o Hibernate gera o ID dele no banco e nos itens por causa do Cascade)
        Pedido pedidoSalvo = repository.save(pedido);

        // 8: Agora que o pedido já tem ID no banco, salva o PAGAMENTO
        pagamentoRepository.save(pagamento);


        // 9. Lógica de Fidelização - respeitando consentimento do usuário
        //  1 ponto a cada 10 reais gastos. //TODO: esta regra poderia ficar centralizada, o valor do banco de dados, etc 
        int pontosGanhos = pedidoSalvo.getValorTotal().divide(new BigDecimal("10.00"), java.math.RoundingMode.DOWN).intValue();
        if (pontosGanhos > 0 && Boolean.TRUE.equals(cliente.getConsentimentoLgpd())) {
            cliente.setPontos(cliente.getPontos() + pontosGanhos); // soma aos pontos já existentes.
            usuarioRepository.save(cliente); // Atualiza o cliente com os novos pontos            
            logAuditoriaService.registrar(LogAuditoriaEnum.FIDELIZACAO, "Cliente " + cliente.getEmail() + " ganhou " + pontosGanhos + " pontos.");
        }

        // 9: Registra a ação de auditoria
        logAuditoriaService.registrar(LogAuditoriaEnum.CRIACAO_PEDIDO, "Pedido " + pedidoSalvo.getId() + " criado no canal " + pedidoSalvo.getCanalPedido() + " no valor de " + pedidoSalvo.getValorTotal());

        
        return pedidoSalvo;
    }

    
    public Pedido atualizarStatus(Long id, StatusPedidoEnum novoStatus) {
        // 1. Busca o pedido (lança exceção se não achar)
        Pedido pedido = findById(id).orElseThrow(() -> new RuntimeException("Pedido não encontrado"));

        // 2. Regra de negócio. Não permitir alterar pedido cancelado
        if (pedido.getStatus() == StatusPedidoEnum.CANCELADO) {
            throw new RuntimeException("Não é possível alterar o status de um pedido cancelado.");
        }

        // 3. Altera o status e salva
        pedido.setStatus(novoStatus);

        // 4. Registra a ação de auditoria
        logAuditoriaService.registrar(LogAuditoriaEnum.MUDANCA_STATUS, "Pedido " + id + " alterado para o status " + novoStatus);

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
