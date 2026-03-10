package com.health.datacenter.data.config;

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
 * OpenAPI配置 - 健康数据服务
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "Bearer Authentication";

    @Value("${server.port:8083}")
    private int serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("健康数据服务 API")
                        .description("提供健康记录管理、疾病数据、用药管理、检验检查、健康指标分析、AI健康分析等功能")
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
                        new Server().url("/api/health").description("通过Gateway访问"),
                        new Server().url("http://localhost:" + serverPort).description("直接访问")
                ));
    }

    @Bean
    public GroupedOpenApi healthDataApi() {
        return GroupedOpenApi.builder()
                .group("健康数据服务")
                .pathsToMatch(
                    "/records/**",
                    "/diseases/**",
                    "/medications/**",
                    "/lab-tests/**",
                    "/indicators/**",
                    "/symptoms/**",
                    "/ai/**",
                    "/statistics/**",
                    "/alerts/**",
                    "/profiles/**"
                )
                .packagesToScan("com.health.datacenter.data.controller")
                .build();
    }
}
