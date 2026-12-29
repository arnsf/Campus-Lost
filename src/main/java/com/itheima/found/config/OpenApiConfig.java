package com.itheima.found.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 接口文档配置（Knife4j / springdoc）。
 * <p>
 * 文档中的服务器地址由配置项 app.base-url 决定：配置了就在文档里写死该地址，
 * 留空则不写服务器地址，在文档页面点「调试」时使用当前访问地址即可。
 */
@Configuration
public class OpenApiConfig {

    /** 可选：指定文档中的服务器地址；留空则使用当前请求地址 */
    @Value("${app.base-url:}")
    private String baseUrl;

    /** 构建接口文档元信息（标题、说明、版本、联系人）与 JWT 鉴权方案 */
    @Bean
    public OpenAPI campusLostOpenAPI() {
        OpenAPI openAPI = new OpenAPI()
                .info(new Info()
                        .title("校园失物招领与认领平台 API")
                        .description("""
                                Campus Lost & Found 后端接口文档（前后端分离）。
                                1. 所有接口统一返回 {code, message, data}，code=200 表示成功。
                                2. 除登录 / 注册 / 搜索 / 详情 / 分类列表外，均需在请求头携带 Authorization: Bearer &lt;token&gt;。
                                3. 业务错误码使用 1xxx 段（如 1001 用户名已存在、1002 重复认领申请）。
                                4. 前端可访问 /doc.html 在线调试。
                                """)
                        .version("1.1.0")
                        .contact(new Contact().name("Campus Lost 后端组")))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("登录返回的 token，请求头：Authorization: Bearer <token>")));
        if (baseUrl != null && !baseUrl.isBlank()) {
            openAPI.servers(List.of(new Server().url(baseUrl).description("当前服务")));
        }
        return openAPI;
    }
}