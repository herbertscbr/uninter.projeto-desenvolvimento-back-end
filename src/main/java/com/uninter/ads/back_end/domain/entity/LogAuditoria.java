package com.uninter.ads.back_end.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;

@Entity
public class LogAuditoria extends AbstractEntity<Long> {

    public LogAuditoria() {
        this.dataHora = LocalDateTime.now();
    }

    public LogAuditoria(String acao, String detalhes) {
        this();
        this.acao = acao;
        this.detalhes = detalhes;
    }

    @Column(nullable = false)
    private String acao; // Ex: "CRIACAO_PEDIDO", "MUDANCA_STATUS"

    @Column(nullable = false)
    private String detalhes; // Ex: "Pedido 5 criado no canal TOTEM com total R$ 50.00"

    @Column(nullable = false)
    private LocalDateTime dataHora;

    
    // Getters e Setters
    public String getAcao() { return acao; }
    public String getDetalhes() { return detalhes;   }
    public LocalDateTime getDataHora() { return dataHora; }

    public void setAcao(String acao) { this.acao = acao; }
    public void setDetalhes(String detalhes) { this.detalhes = detalhes; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    
}
