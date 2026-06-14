package com.unionbiz.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc OpenAPI 3配置
 * <p>替代Swagger 2，自动生成API接口文档</p>
 * <p>访问地址：/swagger-ui.html</p>
 *
 * @author UnionBiz Team
 */
@Configuration
public class SpringDocConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("聚商盈一体化电商系统 API")
                        .description("聚商盈一体化电商系统后端接口文档，基于Spring Boot 3 + Jakarta EE")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("UnionBiz Team")
                                .email("admin@unionbiz.com")))
                .addSecurityItem(new SecurityRequirement().addList("Bearer"))
                .components(new Components()
                        .addSecuritySchemes("Bearer",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT Token认证，格式：Bearer {token}")));
    }
}