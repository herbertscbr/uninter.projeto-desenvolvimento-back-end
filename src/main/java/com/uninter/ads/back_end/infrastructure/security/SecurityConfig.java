package com.uninter.ads.back_end.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Configurações de segurança para a aplicação, incluindo:
     *  - Desabilitar CSRF (Cross-Site Request Forgery) para APIs REST
     *  - Configurar a política de criação de sessão como STATELESS (sem sessão)
     *  - Definir rotas públicas que não exigem autenticação
     *  - Definir que todas as outras rotas exigem autenticação (no futuro)
     * @param http
     * @return
     * @throws Exception
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable()) // Desabilita CSRF para APIs REST (https://josenaldo.com.br/codex-technomanticus-site/03-dominios/tecnologia/java/seguranca/10---csrf-%E2%80%94-por-que-ligado-por-default-e-quando-desligar)
                /* -> "Por isso o Spring Security liga a proteção por default. A decisão arquitetural deles é “seguro por padrão”: você não esquece de ligar o CSRF — você precisa conscientemente desligar quando o modelo de autenticação torna o ataque impossível (como numa API stateless com token no header)". */
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // API não guarda sessão
                .authorizeHttpRequests(auth -> auth
                        // Rotas públicas (não precisam de token)
                        .requestMatchers("/v3/api-docs**", "/swagger-ui**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/auth/**").permitAll()
                        // Por enquanto, está sendo liberado o resto para testar. 
                        // depois, trocaremos para .authenticated() para exigir o token.
                        .anyRequest().permitAll() 
                )
                .build();
    }
    
    
    /**
     * Configura o PasswordEncoder para criptografar senhas usando BCrypt. 
     * (usado no AuthService para cadastrar os usuários)
     * @return
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
