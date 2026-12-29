package com.itheima.found.config;

import com.itheima.found.interceptor.JwtInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Web 层配置：JWT 拦截器注册、跨域策略、上传目录静态资源映射。
 * <p>
 * 与环境相关的行为都通过配置项控制，不在代码里写死：
 * <ul>
 *   <li>跨域来源由配置项 app.cors.allowed-origins 控制</li>
 *   <li>上传目录由 file.upload-dir 控制，默认为工程目录下的 ./upload（相对路径，可整包拷贝）</li>
 * </ul>
 */
@Configuration
@EnableConfigurationProperties(AppProperties.class)
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    /** JWT 拦截器：负责登录校验与身份解析 */
    private final JwtInterceptor jwtInterceptor;

    /** 应用自定义配置（跨域白名单等） */
    private final AppProperties appProperties;

    /** 图片上传目录 */
    @Value("${file.upload-dir:./upload}")
    private String uploadDir;

    /** 注册 JWT 拦截器：仅拦截 /api/** */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 只拦截 /api/**；接口文档（/doc.html、/v3/api-docs）与静态资源不受影响
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")
                // 登录、注册等公开接口在控制器方法上用 @PublicApi 标注，此处无需再维护白名单
                .excludePathPatterns("/api/error");
    }

    /** 配置跨域：来源取配置项，未配置时默认放行所有来源 */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        List<String> origins = appProperties.getCors().getAllowedOrigins();
        if (origins == null || origins.isEmpty()) {
            origins = List.of("*");
        }
        registry.addMapping("/api/**")
                .allowedOriginPatterns(origins.toArray(new String[0]))
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /** 静态资源映射：把 /upload/** 指向本地上传目录 */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 上传的图片通过 /upload/** 访问，映射到本地上传目录
        Path base = Paths.get(uploadDir).toAbsolutePath().normalize();
        String location = base.toUri().toString();
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        registry.addResourceHandler("/upload/**").addResourceLocations(location);
    }
}