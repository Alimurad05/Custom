package com.example.certificate.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI certificateOpenAPI() {
        final String securityScheme = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("Digital Certificate of Origin API")
                        .description("REST API for issuing and verifying digital certificates of origin")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Chamber of Commerce")
                                .email("admin@chamber.az")))
                .addSecurityItem(new SecurityRequirement().addList(securityScheme))
                .components(new Components()
                        .addSecuritySchemes(securityScheme, new SecurityScheme()
                                .name(securityScheme)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
