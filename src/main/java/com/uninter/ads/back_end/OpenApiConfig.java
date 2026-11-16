package com.uninter.ads.back_end;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;

@OpenAPIDefinition(
    info = @Info(
        title = ":: Projeto: Desenvolvimento Back-end (953329)::",
        version = "1.0.0",
        description = "API Spring desenvolvida com fins didáticos para a disciplina de 'Projeto: Desenvolvimento Back-end' / Uninter",
        contact = @Contact(
            name = "Herbert Souza",
            url = "http://localhost:8080/api/swagger-ui/index.html"
        )
    )
)
@SecurityScheme(
    name = "JWT",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    description = "API protegida com spring security com JWT"
)
public class OpenApiConfig {
}
