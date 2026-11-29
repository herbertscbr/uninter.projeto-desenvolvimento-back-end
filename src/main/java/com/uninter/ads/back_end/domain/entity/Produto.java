package com.uninter.ads.back_end.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Entity
@Table(uniqueConstraints = {
    @UniqueConstraint(name = "uk_produto_nome", columnNames = "nome")
})
public class Produto extends AbstractEntity<Long> {

	/* Construtor padrão necessário para o JPA */
	public Produto() {
	}

    @NotBlank(message = "O nome do produto é obrigatório!")
    @Column(nullable = false, unique=true, length=100)
	@Size(min=6, max=100, message="O nome deve conter no minimo {min} caractere e no máximo {max}")
    private String nome;

    @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
	@DecimalMax(value = "9999.99", message= "valor máximo é de R$ 9.999,99")
    @NotNull(message = "O preço é obrigatório")	
    @Column(nullable = false, precision = 6, scale = 2) //6 digitos e duas casas decimais
    private BigDecimal preco;

    @NotNull(message = "A disponibilidade do produto é obrigatória")
    @Column(nullable = false)
    private Boolean disponivel;

    

    // Getters e Setters
    public String     getNome() { return nome; }
    public BigDecimal getPreco() { return preco; }
	public Boolean    getDisponivel() { return disponivel; }

	public void setNome(String nome) { this.nome = nome; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }
    public void setDisponivel(Boolean disponivel) { this.disponivel = disponivel; }
}