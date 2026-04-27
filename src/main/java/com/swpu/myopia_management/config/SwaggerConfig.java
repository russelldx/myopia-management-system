package com.swpu.myopia_management.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SwaggerConfig
 *
 * @author russell
 * @date 2026/1/23
 */
@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("近视防控系统API")
                        .version("1.0")
                        .description("区域性儿童青少年近视防控平台")
                        .termsOfService("http://doc.xiaominfo.com")
                        .license(new License().name("Apache 2.0")
                                .url("http://doc.xiaominfo.com")))
                .components(new Components()
                        .addSecuritySchemes("Authorization",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .bearerFormat("JWT")
                                        .description("请输入Token（不需要加 'Bearer ' 前缀）\n\n" +
                                                "获取方式：调用登录接口后复制返回的 token 字段")));
    }


        /**
         * 全局接口认证配置
         * 自动为所有接口添加 Authorization 认证要求，但排除登录接口
         */
        @Bean
        public GlobalOpenApiCustomizer globalOpenApiCustomizer() {
            return openApi -> {
                // 设置全局安全要求
                if (openApi.getPaths() != null) {
                    openApi.getPaths().forEach((path, pathItem) -> {
                        // 排除不需要认证的接口
                        boolean isPublicEndpoint = path.equals("/front/login")
                                || path.equals("/auth/login")
                                || path.equals("/auth/logout")
                                || path.equals("/auth/send-code")
                                || path.equals("/auth/forgot-password/reset")
                                || path.startsWith("/doc.html")
                                || path.startsWith("/v3/api-docs")
                                || path.startsWith("/swagger-ui");

                        if (!isPublicEndpoint) {
                            // 为所有操作添加安全要求
                            pathItem.readOperations().forEach(operation -> {
                                // 确保每个操作都有安全要求
                                if (operation.getSecurity() == null || operation.getSecurity().isEmpty()) {
                                    operation.addSecurityItem(
                                            new SecurityRequirement().addList("Authorization")
                                    );
                                }
                            });
                        }
                    });
                }
            };
        }
    }
