package com.uninter.ads.back_end.domain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.uninter.ads.back_end.domain.enums.StatusPagamentoEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
public class Pagamento extends AbstractEntity<Long> {

    /* Construtor sem argumentos com inicialização de data e status */
    public Pagamento() {
        this.dataProcessamento = LocalDateTime.now();
        this.status = StatusPagamentoEnum.PENDENTE;
    }

    // Um pedido tem apenas um pagamento associado
    @OneToOne
    @JoinColumn(name = "pedido_id", nullable = false, unique = true, foreignKey = @ForeignKey(name = "fk_pagamento_pedido"))
    @NotNull(message = "O pedido é obrigatório para o pagamento")
    @JsonIgnore // Evita loop infinito no JSON (Pagamento -> Pedido -> Pagamento)
    private Pedido pedido;

    @NotNull(message = "O status do pagamento é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPagamentoEnum status;

    @NotNull(message = "A data de processamento é obrigatória")
    @Column(nullable = false)
    private LocalDateTime dataProcessamento;

    // ID que o gateway externo (mock) devolveria
    @Column(length = 50)
    private String transacaoId; 


    // Getters e Setters
    public Pedido getPedido() { return pedido; }
    public StatusPagamentoEnum getStatus() { return status; }
    public LocalDateTime getDataProcessamento() { return dataProcessamento; }
    public String getTransacaoId() { return transacaoId; }

    public void setPedido(Pedido pedido) { this.pedido = pedido; }
    public void setStatus(StatusPagamentoEnum status) { this.status = status; }
    public void setDataProcessamento(LocalDateTime dataProcessamento) { this.dataProcessamento = dataProcessamento; }
    public void setTransacaoId(String transacaoId) { this.transacaoId = transacaoId; }
}
