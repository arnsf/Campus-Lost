package com.itheima.found.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 接口文档配置（Knife4j / springdoc）
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI campusLostOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("校园失物招领与认领平台 API")
                        .description("Campus Lost & Found 后端接口文档：登录认证、失物/招领信息、认领申请与审核、图片上传、留言、分类管理、数据统计。")
                        .version("1.0.0"))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("登录返回的 token，请求头：Authorization: Bearer <token>")));
    }
}
