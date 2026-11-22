package com.uninter.ads.back_end.api.dto;

import com.uninter.ads.back_end.domain.entity.Usuario;
import com.uninter.ads.back_end.domain.enums.PerfilUsuarioEnum;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioRequestDTO(
        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 6, max = 100, message = "O nome deve ter entre 6 e 100 caracteres")
        String nome,

        @Email(message = "Formato de e-mail inválido")
        @NotBlank(message = "O e-mail é obrigatório")
        String email,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres")
        String senha,

        @NotNull(message = "O perfil é obrigatório")
        PerfilUsuarioEnum perfil,

        @NotNull(message = "O consentimento LGPD é obrigatório")
        Boolean consentimentoLgpd
) {
    // Converte o DTO para a Entidade
    public Usuario toEntity() {
        Usuario usuario = new Usuario();
        usuario.setNome(this.nome);
        usuario.setEmail(this.email);
        usuario.setSenha(this.senha);
        usuario.setPerfil(this.perfil);
        usuario.setConsentimentoLgpd(this.consentimentoLgpd);
        // A dataConsentimento será preenchida pelo Service (via AuthService ou UsuarioService)
        return usuario;
    }
}