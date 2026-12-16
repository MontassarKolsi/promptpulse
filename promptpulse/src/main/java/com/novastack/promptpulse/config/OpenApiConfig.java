package com.novastack.promptpulse.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI promptPulseOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("PromptPulse API")
                        .description("""
                                REST API for PromptPulse, an AI usage monitoring
                                and management platform.

                                The API provides engineer management, AI model
                                management, token usage tracking, quota monitoring,
                                and AI assistant interactions.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("PromptPulse Development Team")
                        )
                );
    }
}