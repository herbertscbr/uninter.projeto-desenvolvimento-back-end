package com.uninter.ads.back_end.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
public class Estoque extends AbstractEntity<Long> {

    public Estoque() {
        // Construtor padrão necessário para o JPA
    }

    @ManyToOne
    @JoinColumn(name = "produto_id", nullable = false, foreignKey = @ForeignKey(name = "fk_estoque_produto"))
    @NotNull(message = "O produto é obrigatório")
    private Produto produto;

    @ManyToOne
    @JoinColumn(name = "unidade_id", nullable = false, foreignKey = @ForeignKey(name = "fk_estoque_unidade"))
    @NotNull(message = "A unidade é obrigatória")
    private Unidade unidade;

    @NotNull(message = "A quantidade é obrigatória")
    @Min(value = 0, message = "A quantidade não pode ser negativa")
    @Column(nullable = false)
    private Integer quantidade;   

    
    // Getters e Setters
    public Produto getProduto() { return produto; }
    public Unidade getUnidade() { return unidade; }
    public Integer getQuantidade() { return quantidade; }
    public void setProduto(Produto produto) { this.produto = produto; }
    public void setUnidade(Unidade unidade) { this.unidade = unidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
}