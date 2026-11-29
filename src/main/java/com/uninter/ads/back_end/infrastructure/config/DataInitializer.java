package com.uninter.ads.back_end.infrastructure.config;

import com.uninter.ads.back_end.domain.entity.Usuario;
import com.uninter.ads.back_end.domain.enums.PerfilUsuarioEnum;
import com.uninter.ads.back_end.infrastructure.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Verifica se o banco está vazio (se o admin ainda não existe)
        if (usuarioRepository.count() == 0) {
            
            Usuario admin = new Usuario();
            admin.setNome("Administrador Raízes");
            admin.setEmail("admin@raizes.com");
            admin.setSenha(passwordEncoder.encode("admin123")); // Senha criptografada na hora
            admin.setPerfil(PerfilUsuarioEnum.ADMIN);
            admin.setConsentimentoLgpd(true);
            admin.setDataConsentimento(LocalDateTime.now());
            admin.setPontos(0);

            usuarioRepository.save(admin);
            
            System.out.println("=====================================================");
            System.out.println("SEED: Usuário ADMIN criado com sucesso!");
            System.out.println("Login: admin@raizes.com");
            System.out.println("Senha: admin123");
            System.out.println("=====================================================");
        }
    }
}
