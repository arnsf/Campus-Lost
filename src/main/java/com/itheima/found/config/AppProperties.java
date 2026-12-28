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
        /**
         * 管理员 id 起始段（预留配置，当前代码未读取）。
         * <p>
         * 注意：真正让管理员 id 从 100001 开始的是建表脚本 schema.sql 中的
         * AUTO_INCREMENT = 100001，不是这里的字段；admin.id-base 仅为后续扩展保留。
         */
        private long idBase = 100000L;
    }
}
