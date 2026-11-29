package com.uninter.ads.back_end.domain.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(uniqueConstraints = {
    @UniqueConstraint(name = "uk_unidade_endereco", columnNames = "endereco")
})
public class Unidade extends AbstractEntity<Long> {

    /* Construtor padrão necessário para o JPA */
    public Unidade() {     
    }

    /* Construtor com parâmetros para facilitar a criação de instâncias */
    public Unidade(String nome, String endereco) {
        this.nome = nome;
        this.endereco = endereco;
    }


    @NotBlank(message = "O nome da unidade é obrigatório")
    @Size(min=6, max=100, message="O nome deve conter no minimo {min} caractere e no máximo {max}")
    @Column(nullable = false, length=100) 
    private String nome;


    @NotBlank(message = "O endereço é obrigatório")
    @Size(min=10, max=256, message="O endereço deve conter no minimo {min} caractere e no máximo {max}")
    @Column(nullable = false, unique=true, length=256) 
    private String endereco;
    
           
    // Getters e Setters
    public String getNome()     { return nome; }
    public String getEndereco() { return endereco; }

    public void setNome(String nome)         { this.nome = nome; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
}
