package com.itheima.found.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 应用自定义配置（application.yml 中 app.* 节点）。
 * 全部配置项都带默认值，保证不额外配置也能正常启动。
 */
@Data
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Cors cors = new Cors();

    private Admin admin = new Admin();

    @Data
    public static class Cors {
        /** 前端来源白名单；["*"] 表示不限制 */
        private List<String> allowedOrigins = new ArrayList<>(Arrays.asList("*"));
    }

    @Data
    public static class Admin {
        /** 管理员 id 起始段，sys_admin 的 id 从 100001 起，与 sys_user id 空间不重叠 */
        private long idBase = 100000L;
    }
}
