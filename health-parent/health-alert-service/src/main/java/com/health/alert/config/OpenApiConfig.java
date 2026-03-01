package com.health.alert.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;

/**
 * OpenAPI配置类
 * 配置Swagger UI用于API文档展示
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8086}")
    private int serverPort;

    @Value("${spring.application.name:health-alert-service}")
    private String applicationName;

    @Bean
    public OpenAPI alertOpenAPI() {
        return new OpenAPI()
                // API基本信息
                .info(new Info()
                        .title("健康管理预警服务API")
                        .description("""
                                ## 健康管理预警服务API文档

                                本服务提供健康数据预警、预警规则管理、预警处理等功能。

                                ### 主要功能
                                - 预警管理：创建、查询、更新、删除预警
                                - 预警规则：配置和管理各种健康数据的预警规则
                                - 预警处理：记录和处理预警事件
                                - 统计分析：提供预警统计数据和趋势分析

                                ### 认证方式
                                API使用JWT Bearer Token进行认证，请在请求头中添加：
                                `Authorization: Bearer <your-token>`
                                """)
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Health System Team")
                                .email("support@health-system.com")
                                .url("https://health-system.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                // 服务器配置
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("本地开发环境"),
                        new Server()
                                .url("http://dev-api.health-system.com")
                                .description("开发测试环境"),
                        new Server()
                                .url("https://api.health-system.com")
                                .description("生产环境")
                ))
                // 安全配置
                .components(new Components()
                        // 安全方案
                        .addSecuritySchemes("bearer-jwt",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT认证令牌，格式：Bearer {token}")
                                        .in(SecurityScheme.In.HEADER))
                        // 通用响应
                        .addSchemas("ApiResponse", createApiResponseSchema())
                        .addSchemas("PageResult", createPageResultSchema())
                        .addSchemas("ErrorResult", createErrorResultSchema())
                )
                // 全局安全要求（可针对特定接口禁用）
                .addSecurityItem(new SecurityRequirement().addList("bearer-jwt"))
                // 通用响应
                .paths(Map.of(
                        "/api/uncategorized",
                        new ApiResponses()
                                .addApiResponse("200", new ApiResponse()
                                        .description("成功响应")
                                        .content(new Content()
                                                .addMediaType("application/json",
                                                        new MediaType().schema(new Schema<>().$ref("#/components/schemas/ApiResponse")))))
                                .addApiResponse("400", new ApiResponse()
                                        .description("请求参数错误")
                                        .content(new Content()
                                                .addMediaType("application/json",
                                                        new MediaType().schema(new Schema<>().$ref("#/components/schemas/ErrorResult")))))
                                .addApiResponse("401", new ApiResponse()
                                        .description("未授权")
                                        .content(new Content()
                                                .addMediaType("application/json",
                                                        new MediaType().schema(new Schema<>().$ref("#/components/schemas/ErrorResult")))))
                                .addApiResponse("404", new ApiResponse()
                                        .description("资源不存在")
                                        .content(new Content()
                                                .addMediaType("application/json",
                                                        new MediaType().schema(new Schema<>().$ref("#/components/schemas/ErrorResult")))))
                                .addApiResponse("500", new ApiResponse()
                                        .description("服务器错误")
                                        .content(new Content()
                                                .addMediaType("application/json",
                                                        new MediaType().schema(new Schema<>().$ref("#/components/schemas/ErrorResult")))))
                ));
    }

    /**
     * 创建通用API响应Schema
     */
    private Schema<?> createApiResponseSchema() {
        return new Schema<>()
                .type("object")
                .description("通用API响应")
                .addProperty("code", new Schema<>().type("integer").description("响应码，200表示成功"))
                .addProperty("message", new Schema<>().type("string").description("响应消息"))
                .addProperty("data", new Schema<>().description("响应数据"))
                .addProperty("timestamp", new Schema<>().type("string").format("date-time").description("响应时间戳"));
    }

    /**
     * 创建分页响应Schema
     */
    private Schema<?> createPageResultSchema() {
        return new Schema<>()
                .type("object")
                .description("分页响应")
                .addProperty("records", new Schema<>()
                        .type("array")
                        .description("数据记录列表"))
                .addProperty("total", new Schema<>()
                        .type("long")
                        .description("总记录数"))
                .addProperty("size", new Schema<>()
                        .type("integer")
                        .description("每页大小"))
                .addProperty("current", new Schema<>()
                        .type("long")
                        .description("当前页码"))
                .addProperty("pages", new Schema<>()
                        .type("long")
                        .description("总页数"));
    }

    /**
     * 创建错误响应Schema
     */
    private Schema<?> createErrorResultSchema() {
        return new Schema<>()
                .type("object")
                .description("错误响应")
                .addProperty("code", new Schema<>()
                        .type("integer")
                        .description("错误码"))
                .addProperty("message", new Schema<>()
                        .type("string")
                        .description("错误消息"))
                .addProperty("path", new Schema<>()
                        .type("string")
                        .description("请求路径"))
                .addProperty("timestamp", new Schema<>()
                        .type("string")
                        .format("date-time")
                        .description("错误时间戳"))
                .addProperty("traceId", new Schema<>()
                        .type("string")
                        .description("追踪ID"));
    }
}
