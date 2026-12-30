package com.tomazbr9.buildprice;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@OpenAPIDefinition(info = @Info(
        title = "BuildPrice API",
        version = "v1",
        description = """
                Cadastre um usuário e faça login em /api/auth/login.
                Em Authorize, cole apenas o accessToken. O Swagger adiciona o prefixo Bearer.
                Ao renovar a sessão, substitua os dois tokens pelos valores recebidos.
                """
))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfiguration {
}
