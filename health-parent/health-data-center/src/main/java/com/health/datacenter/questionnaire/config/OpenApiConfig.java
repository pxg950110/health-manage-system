package com.health.datacenter.questionnaire.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI配置 - 问卷服务
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "Bearer Authentication";

    @Value("${server.port:8084}")
    private int serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("问卷服务 API")
                        .description("提供健康问卷模板管理、用户问卷填写、问卷结果统计等功能")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Health Management System")
                                .email("support@health.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME,
                                new SecurityScheme()
                                        .name(SECURITY_SCHEME_NAME)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("请输入JWT token，格式: Bearer {token}")))
                .servers(List.of(
                        new Server().url("/api/questionnaire").description("通过Gateway访问"),
                        new Server().url("http://localhost:" + serverPort).description("直接访问")
                ));
    }

    @Bean
    public GroupedOpenApi questionnaireApi() {
        return GroupedOpenApi.builder()
                .group("问卷服务")
                .pathsToMatch("/templates/**", "/user-questionnaires/**", "/submit/**")
                .packagesToScan("com.health.datacenter.questionnaire.controller")
                .build();
    }
}
