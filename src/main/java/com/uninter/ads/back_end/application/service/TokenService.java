package com.uninter.ads.back_end.application.service;

import com.uninter.ads.back_end.domain.entity.Usuario;
import com.uninter.ads.back_end.infrastructure.config.ConfigUtils;
import com.uninter.ads.back_end.infrastructure.repository.UsuarioRepository;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class TokenService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    private final PasswordEncoder passwordEncoder = null;

    @Value("${api.security.token.secret}")
    private String secret;

    /**
     * Método para registrar um novo usuário com senha criptografada e data de consentimento
     * @param usuario
     * @return
     */
    public Usuario registrar(Usuario usuario) {
        usuario.setSenha(/* new BCryptPasswordEncoder() */passwordEncoder.encode(usuario.getSenha()));
        usuario.setDataConsentimento(LocalDateTime.now()); // Registro LGPD
        return usuarioRepository.save(usuario);
    }

    public String gerarToken(Usuario usuario) {
        try {
            var algorithm = Algorithm.HMAC256(secret); // ConfigUtils.get("chave_secreta")
            return JWT.create()
                    .withIssuer("raizes-do-nordeste")
                    .withSubject(usuario.getEmail()) // Usa o email
                    .withClaim("perfil", usuario.getPerfil().name()) // Adiciona o perfil
                    .withExpiresAt(dataExpiracao())
                    .sign(algorithm);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar token", e);
        }
    }

    
    private Instant dataExpiracao() {
        return LocalDateTime.now().plusHours(2).toInstant(ZoneOffset.of("-03:00"));
    }
}