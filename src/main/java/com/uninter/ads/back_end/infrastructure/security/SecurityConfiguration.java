package com.uninter.ads.back_end.infrastructure.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


/**
 * SecurityConfiguration
 * 
 *  adaptado do curso "Spring Boot 3: aplique boas práticas e proteja uma API Rest" :https://cursos.alura.com.br/course/spring-boot-aplique-boas-praticas-proteja-api-rest
 *  demais cursos da formação "Java e Spring Boot": https://cursos.alura.com.br/formacao-spring-boot-3
 * 
 */
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Autowired
    private SecurityFilter securityFilter;


     /**
     * Configurações de segurança para a aplicação, incluindo:
     *  - Desabilitar CSRF (Cross-Site Request Forgery) para APIs REST
     *  - Configurar a política de criação de sessão como STATELESS (sem sessão)
     *  - Definir rotas públicas que não exigem autenticação
     *  - Definir que todas as outras rotas exigem autenticação
     * @param http
     * @return
     * @throws Exception
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/auth/**").permitAll()
                        
                        // Rotas públicas de leitura
                        .requestMatchers(HttpMethod.GET, "/produtos/**", "/unidades/**").permitAll()
                        
                        // Rotas protegidas de produtos com perfil específico de ADMIN:
                        .requestMatchers(HttpMethod.POST,   "/produtos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,    "/produtos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/produtos/**").hasRole("ADMIN")

                        // NOVO: Apenas ADMIN ou GERENTE podem movimentar estoque
                        .requestMatchers(HttpMethod.POST, "/estoques/**").hasAnyRole("ADMIN", "GERENTE")


                        // Protegendo Unidades
                        .requestMatchers(HttpMethod.POST, "/unidades/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/unidades/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/unidades/**").hasRole("ADMIN")

                        // Protegendo Usuários (apenas Admin gerencia, mas o próprio usuário pode ver seus dados)
                        .requestMatchers(HttpMethod.POST, "/usuarios/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/usuarios/**").hasRole("ADMIN")

                        // Apenas perfis operacionais podem listar todos os pedidos
                        .requestMatchers(HttpMethod.GET, "/pedidos/**").hasAnyRole("ADMIN", "GERENTE", "ATENDENTE", "COZINHA")
                        
                        // Qualquer outra rota que não foi listada acima exige "ao menos" um token válido, não importando qual a 'ROLE'
                        .anyRequest().authenticated()
                )
                .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}