package com.uninter.ads.back_end.api.dto;

import com.uninter.ads.back_end.domain.entity.Unidade;

public record UnidadeResponseDTO(
        Long id,
        String nome,
        String endereco
        
) {
    // Converte a Entidade para o DTO
    public static UnidadeResponseDTO fromEntity(Unidade entity) {
        return new UnidadeResponseDTO(
                entity.getId(),
                entity.getNome(),
                entity.getEndereco()
        );
    } 
}