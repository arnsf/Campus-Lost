package com.itheima.found.controller;

import com.itheima.found.annotation.PublicApi;
import com.itheima.found.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 系统类接口：健康检查与环境信息，供前后端联调与部署探活使用。
 */
@Tag(name = "系统", description = "健康检查与环境信息")
@RestController
public class SystemController {

    @Value("${spring.application.name:campus-lost}")
    private String appName;

    @Value("${app.base-url:}")
    private String baseUrl;

    @Operation(summary = "健康检查", description = "公开接口。服务存活即返回 200，用于部署探活与前端启动前的环境检测")
    @PublicApi
    @GetMapping("/api/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("status", "UP");
        data.put("app", appName);
        data.put("time", LocalDateTime.now());
        data.put("baseUrl", baseUrl);
        return Result.success(data);
    }
}
