package com.uninter.ads.back_end.api.controller;

import com.uninter.ads.back_end.api.dto.LoginRequestDTO;
import com.uninter.ads.back_end.application.service.TokenService;
import com.uninter.ads.back_end.domain.entity.Usuario;
import com.uninter.ads.back_end.infrastructure.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AutenticacaoController {

    @Autowired
    private TokenService tokenService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     *  Endpoint para cadastrar um novo usuário
     * @param usuario
     * @return
     */
    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(@RequestBody Usuario usuario) {
        Usuario novoUsuario = tokenService.registrar(usuario);
        return ResponseEntity.ok(Map.of("mensagem", "Usuário criado", "id", novoUsuario.getId()));
    }


    /**
     * Endpoint para realizar o login do usuário
     * @param loginRequestDTO
     * @return
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO loginRequestDTO) {
        Usuario usuario = usuarioRepository.findByEmail(loginRequestDTO.email())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        // Verifica se a senha digitada bate com a senha criptografada no banco
        if (passwordEncoder.matches(loginRequestDTO.senha(), usuario.getSenha())) {
            String token = tokenService.gerarToken(usuario);
            return ResponseEntity.ok(Map.of(
                    "token", token,
                    "perfil", usuario.getPerfil().name()
            ));
        }
        
        return ResponseEntity.status(401).body(Map.of("erro", "Senha inválida"));
    }
}
