package com.uninter.ads.back_end.domain.entity;

import com.uninter.ads.back_end.domain.enums.CanalPedidoEnum;
import com.uninter.ads.back_end.domain.enums.StatusPedidoEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Pedido extends AbstractEntity<Long> {

    /* 
      Construtor pedido sem argumentos, mas com valores padrão
      Um pedido nunca deve ser criado sem status ou data,
    */
    public Pedido() {
        this.dataCriacao = LocalDateTime.now();
        this.status = StatusPedidoEnum.AGUARDANDO_PAGAMENTO;
        this.valorTotal = BigDecimal.ZERO;
    }

    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false, foreignKey = @ForeignKey(name = "fk_pedido_usuario"))
    @NotNull(message = "O cliente é obrigatório")
    private Usuario cliente;

    @ManyToOne
    @JoinColumn(name = "unidade_id", nullable = false, foreignKey = @ForeignKey(name = "fk_pedido_unidade"))
    @NotNull(message = "A unidade é obrigatória")
    private Unidade unidade;

    // um pedido pode ter de 1 a 'N' itens, e cada item pertence a um pedido
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @Size(min = 1, message = "O pedido deve ter pelo menos um item")
    private List<ItemPedido> itens = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @NotNull(message = "O canal do pedido é obrigatório")
    @Column(name = "canal_pedido", nullable = false)
    private CanalPedidoEnum canalPedido;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "O status do pedido é obrigatório")
    @Column(nullable = false)
    private StatusPedidoEnum status;

    @NotNull(message = "O valor total do pedido é obrigatório")
    @Column(nullable = false, precision = 6, scale = 2) //6 digitos e duas casas decimais
    private BigDecimal valorTotal;

    @NotNull(message = "A data de criação do pedido é obrigatória")
    @PastOrPresent(message = "A data de Criação não pode ser no futuro")    
    @Column(nullable = false)
    private LocalDateTime dataCriacao;
   
   

    // Método auxiliar para adicionar itens e calcular o total
    public void adicionarItem(ItemPedido item) {
        this.itens.add(item);
        item.setPedido(this);
        this.valorTotal = this.valorTotal.add(item.getPrecoUnitario().multiply(new BigDecimal(item.getQuantidade())));
    }
    //OBS: DDD não significa colocar todas as regras nas entidades. Algumas regras poderiam pertencer a "serviços de domínio", especialmente quando envolvem mais de uma entidade ou agregado.



    // Getters e Setters
    public Usuario getCliente() { return cliente; }
    public Unidade getUnidade() { return unidade; }
    public CanalPedidoEnum getCanalPedido() { return canalPedido; }
    public StatusPedidoEnum getStatus() { return status; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public List<ItemPedido> getItens() { return itens; }

    public void setCliente(Usuario cliente) { this.cliente = cliente; }
    public void setUnidade(Unidade unidade) { this.unidade = unidade; }
    public void setCanalPedido(CanalPedidoEnum canalPedido) { this.canalPedido = canalPedido; }
    public void setStatus(StatusPedidoEnum status) { this.status = status; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }
    //public void setItens(List<ItemPedido> itens) { this.itens = itens; } a única forma é via método adicionarItem, para garantir que o valor total seja atualizado corretamente
}