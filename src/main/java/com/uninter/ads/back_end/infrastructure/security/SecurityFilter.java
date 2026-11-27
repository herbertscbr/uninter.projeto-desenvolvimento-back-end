package com.uninter.ads.back_end.infrastructure.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.uninter.ads.back_end.domain.entity.Usuario;
import com.uninter.ads.back_end.infrastructure.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * SecurityFilter
 * 
 *  adaptado do curso "Spring Boot 3: aplique boas práticas e proteja uma API Rest" :https://cursos.alura.com.br/course/spring-boot-aplique-boas-praticas-proteja-api-rest
 *  demais cursos da formação "Java e Spring Boot": https://cursos.alura.com.br/formacao-spring-boot-3
 * 
 */
@Component
public class SecurityFilter extends OncePerRequestFilter {

    @Autowired private UsuarioRepository usuarioRepository;

    @Value("${api.security.token.secret}")
    private String secret;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        var tokenJWT = recuperarToken(request);

        if (tokenJWT != null) {
            try {
                var algorithm = Algorithm.HMAC256(secret);
                var subject = JWT.require(algorithm).build().verify(tokenJWT).getSubject();
                
                Usuario usuario = usuarioRepository.findByEmail(subject) // ver em tokenService e definição de "withSubject"
                        .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
                
                // AUTORIZAÇÃO POR PERFIL: tratamento que não havia no exemplo da Alura
                var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getPerfil().name()));
                var authentication = new UsernamePasswordAuthenticationToken(usuario, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (JWTVerificationException e) {
                // Token inválido, deixa o Spring Security barrar depois
            }
        }

        filterChain.doFilter(request, response);
    }

    private String recuperarToken(HttpServletRequest request) {
        var authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.replace("Bearer ", "");
        }
        return null;
    }
}