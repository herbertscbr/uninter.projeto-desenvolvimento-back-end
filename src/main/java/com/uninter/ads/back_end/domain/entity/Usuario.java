package com.uninter.ads.back_end.domain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.uninter.ads.back_end.domain.enums.PerfilUsuarioEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;


@Entity //@Table(name = "usuarios")
@Table(uniqueConstraints = {
    @UniqueConstraint(name = "uk_usuario_email", columnNames = "email")
})
public class Usuario extends AbstractEntity<Long> {

    public Usuario() {
        // Construtor padrão necessário para o JPA
    }

    @NotBlank(message = "O nome é obrigatório")
    @Size(min=6, max=100, message="O nome deve conter no minimo {min} caractere e no máximo {max}")
    private String nome;

    @Email(message = "Formato de e-mail inválido")
    @NotBlank(message = "O e-mail é obrigatório")
    @Column(unique = true, nullable = false)
    private String email;

    @JsonIgnore // Impede que a senha vá no JSON de resposta
    @NotBlank(message = "A senha é obrigatória")
    @Column(nullable = false)
    private String senha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PerfilUsuarioEnum perfil;

    // LGPD
    @NotNull(message = "O consentimento é obrigatório")
    @Column(nullable = false)
    private Boolean consentimentoLgpd = false;

    //@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) // -> 2026-08-16
    @NotNull(message = "A data de criação do pedido é obrigatória")
    @PastOrPresent(message = "A data de Consentimento não pode ser no futuro")
    @Column(nullable = false)
    private LocalDateTime dataConsentimento;

    // Fidelização de clientes
    @Column(nullable = false)
    private Integer pontos = 0;

    

    // Getters e Setters
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getSenha() { return senha; }
    public PerfilUsuarioEnum getPerfil() { return perfil; }
    public Boolean getConsentimentoLgpd() { return consentimentoLgpd; }
    public LocalDateTime getDataConsentimento() { return dataConsentimento; }
    public Integer getPontos() { return pontos; }
    
    public void setNome(String nome) { this.nome = nome; }
    public void setEmail(String email) { this.email = email; }
    public void setSenha(String senha) { this.senha = senha; }
    public void setPerfil(PerfilUsuarioEnum perfil) { this.perfil = perfil; }
    public void setConsentimentoLgpd(Boolean consentimentoLgpd) { this.consentimentoLgpd = consentimentoLgpd; }
    public void setDataConsentimento(LocalDateTime dataConsentimento) { this.dataConsentimento = dataConsentimento; }
    public void setPontos(Integer pontos) { this.pontos = pontos; }
}