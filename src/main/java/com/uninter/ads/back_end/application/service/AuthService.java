package com.uninter.ads.back_end.application.service;

import com.uninter.ads.back_end.domain.entity.Usuario;
import com.uninter.ads.back_end.infrastructure.config.ConfigUtils;
import com.uninter.ads.back_end.infrastructure.repository.UsuarioRepository;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class AuthService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    private final PasswordEncoder passwordEncoder = null;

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

    
    /**
     * Método para gerar o Token JWT
     * @param usuario
     * @return
     */
    public String gerarToken(Usuario usuario) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(ConfigUtils.get("chave_secreta")); // Chave do JWT
            return JWT.create()
                    .withIssuer("raizes-do-nordeste")
                    .withSubject(usuario.getEmail())
                    .withClaim("perfil", usuario.getPerfil().name())
                    .withExpiresAt(LocalDateTime.now().plusHours(2).toInstant(ZoneOffset.of("-03:00")))
                    .sign(algorithm);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar token", e);
        }
    }
}