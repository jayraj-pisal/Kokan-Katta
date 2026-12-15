package com.kokankatta.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String BEARER_AUTH_SCHEME = "FirebaseBearerAuth";

    @Bean
    public OpenAPI kokanKattaOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("KokanKatta API")
                        .version("0.1.0")
                        .description("Backend API for KokanKatta (Mess Kaku) – Traditional Konkani Food Mess Management")
                        .contact(new Contact().name("KokanKatta Engineering")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH_SCHEME))
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH_SCHEME, new SecurityScheme()
                                .name(BEARER_AUTH_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Provide a valid Firebase ID Token obtained from Firebase Authentication")));
    }
}
