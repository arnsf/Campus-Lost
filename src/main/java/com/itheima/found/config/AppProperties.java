package com.itheima.found.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 应用自定义配置（application.yml 中 app.* 节点）。
 * <p>
 * 全部配置项都带默认值，保证不额外配置也能正常启动。
 */
@Data
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    /** 跨域相关配置 */
    private Cors cors = new Cors();

    /** 管理员相关配置 */
    private Admin admin = new Admin();

    /** 跨域配置 */
    @Data
    public static class Cors {
        /** 前端来源白名单；["*"] 表示不限制 */
        private List<String> allowedOrigins = new ArrayList<>(Arrays.asList("*"));
    }

    /** 管理员配置 */
    @Data
    public static class Admin {
        /**
         * 管理员 id 起始段（预留配置，当前代码未读取）。
         * <p>
         * 实际让管理员 id 从 100001 开始的是 sys_admin 表的自增起始值，
         * 与 sys_user 的 id 空间错开；admin.id-base 仅为后续扩展保留。
         */
        private long idBase = 100000L;
    }
}