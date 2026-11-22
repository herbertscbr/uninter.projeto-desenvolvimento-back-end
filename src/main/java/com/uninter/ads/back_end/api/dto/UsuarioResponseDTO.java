package com.uninter.ads.back_end.api.dto;

import com.uninter.ads.back_end.domain.entity.Usuario;
import com.uninter.ads.back_end.domain.enums.PerfilUsuarioEnum;
import java.time.LocalDateTime;

public record UsuarioResponseDTO(
        Long id,
        String nome,
        String email,
        PerfilUsuarioEnum perfil,
        Boolean consentimentoLgpd,
        LocalDateTime dataConsentimento
) {
    
    // Converte a Entidade para o DTO
    public static UsuarioResponseDTO fromEntity(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil(),
                usuario.getConsentimentoLgpd(),
                usuario.getDataConsentimento()
        );
    }
}