package com.uninter.ads.back_end.api.dto;

import jakarta.validation.constraints.NotBlank;
import com.uninter.ads.back_end.domain.entity.Unidade;


public record UnidadeRequestDTO(
        @NotBlank(message = "O nome da Unidade é obrigatório") String nome,
        @NotBlank(message = "O endereço é obrigatório")  String endereco
)
    {        
        
        public Unidade toEntity() {
          Unidade entity = new Unidade();
          entity.setNome(this.nome);
          entity.setEndereco(this.endereco);                  
          return entity;
        }
}
