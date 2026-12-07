package com.herramientas.v1.shared.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

        @Bean
        public OpenAPI openApi() {
                final String bearerScheme = "bearerAuth";
                return new OpenAPI()
                                .info(new Info()
                                                .title("Herramientas V1")
                                                .version("1.0.0")
                                                .description(
                                                                "Herramientas V1 - API que vamos estar haciendo nose probando cositas"))
                                .addSecurityItem(new SecurityRequirement().addList(bearerScheme))
                                .components(new Components()
                                                .addSecuritySchemes(bearerScheme, new SecurityScheme()
                                                                .name(bearerScheme)
                                                                .type(SecurityScheme.Type.HTTP)
                                                                .scheme("bearer")
                                                                .bearerFormat("JWT / of_test_... / of_live_...")));
        }
}