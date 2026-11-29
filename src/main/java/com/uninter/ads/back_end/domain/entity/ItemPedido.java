package com.uninter.ads.back_end.domain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * ItemPedido
 * 
 */
@Entity
public class ItemPedido extends AbstractEntity<Long> {

     /* Construtor padrão necessário para o JPA */
    public ItemPedido() {}

    @ManyToOne
    @JoinColumn(name = "pedido_id", nullable = false, foreignKey = @ForeignKey(name = "fk_itempedido_pedido"))
    @NotNull(message = "O pedido é obrigatório")
    @JsonIgnore // Evita loop infinito na hora de gerar o JSON do Pedido
    private Pedido pedido;

    @ManyToOne
    @JoinColumn(name = "produto_id", nullable = false, foreignKey = @ForeignKey(name = "fk_itempedido_produto"))
    @NotNull(message = "O produto é obrigatório")
    private Produto produto;

    @Min(value = 1, message = "A quantidade mínima é 1")
    @Max (value = 50, message = "A quantidade máxima é 50")
    @NotNull(message = "A quantidade é obrigatória")
    @Column(nullable = false)
    private Integer quantidade;

    
    @Column(nullable = false, precision = 6, scale = 2) //6 digitos e duas casas decimais
    private BigDecimal precoUnitario;

    

    // Getters e Setters
    public Pedido getPedido() { return pedido; }
    public Produto getProduto() { return produto; }
    public Integer getQuantidade() { return quantidade; }
    public BigDecimal getPrecoUnitario() { return precoUnitario; }
    
    public void setPedido(Pedido pedido) { this.pedido = pedido; }
    public void setProduto(Produto produto) { this.produto = produto; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
    public void setPrecoUnitario(BigDecimal precoUnitario) { this.precoUnitario = precoUnitario; }
}