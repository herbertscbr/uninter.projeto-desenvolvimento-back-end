package com.uninter.ads.back_end.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.LocalDateTime;

import com.uninter.ads.back_end.domain.enums.LogAuditoriaEnum;

@Entity
public class LogAuditoria extends AbstractEntity<Long> {

    public LogAuditoria() {
        this.dataHora = LocalDateTime.now();
    }

    public LogAuditoria(LogAuditoriaEnum acao, String detalhes) {
        this();
        this.acao = acao;
        this.detalhes = detalhes;
    }

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private LogAuditoriaEnum acao; // Ex: "CRIACAO_PEDIDO", "MUDANCA_STATUS"

    @Column(nullable = false)
    private String detalhes; // Ex: "Pedido 5 criado no canal TOTEM com total R$ 50.00"

    @Column(nullable = false)
    private LocalDateTime dataHora;

    
    // Getters e Setters
    public LogAuditoriaEnum getAcao() { return acao; }
    public String getDetalhes() { return detalhes;   }
    public LocalDateTime getDataHora() { return dataHora; }

    public void setAcao(LogAuditoriaEnum acao) { this.acao = acao; }
    public void setDetalhes(String detalhes) { this.detalhes = detalhes; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    
}
