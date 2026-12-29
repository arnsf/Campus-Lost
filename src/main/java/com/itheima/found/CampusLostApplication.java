package com.itheima.found;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 应用启动类：Spring Boot 入口。
 * <p>
 * 自动扫描 Mapper 接口、加载配置类与拦截器，启动时输出访问地址提示。
 */
@SpringBootApplication
public class CampusLostApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusLostApplication.class, args);
    }

}