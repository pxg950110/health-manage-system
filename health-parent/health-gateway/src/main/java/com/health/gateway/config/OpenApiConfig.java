package com.health.gateway.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${spring.application.name:api-gateway}")
    private String applicationName;

    @Bean
    public List<GroupedOpenApi> groupedOpenApis() {
        return List.of(
                GroupedOpenApi.builder()
                        .group("health-auth-service")
                        .pathsToMatch("/api/auth/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("health-user-service")
                        .pathsToMatch("/api/user/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("health-data-service")
                        .pathsToMatch("/api/health/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("health-questionnaire-service")
                        .pathsToMatch("/api/questionnaire/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("health-ai-service")
                        .pathsToMatch("/api/ai/**")
                        .build()
        );
    }
}
