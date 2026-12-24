package com.itheima.found.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 启动提示：把「换机器就能跑」的关键信息在控制台一次性说明白，
 * 避免队友拉到代码后卡在数据库连接或登录令牌上。
 */
@Slf4j
@Component
public class StartupHint implements ApplicationRunner {

    @Value("${server.port:8080}")
    private String port;

    @Value("${spring.datasource.username:root}")
    private String dbUsername;

    @Value("${spring.datasource.password:}")
    private String dbPassword;

    @Value("${file.upload-dir:./upload}")
    private String uploadDir;

    @Value("${app.cors.allowed-origins:*}")
    private String corsOrigins;

    @Override
    public void run(ApplicationArguments args) {
        log.info("""

                ================================================================
                  Campus Lost 后端已就绪
                ---------------------------------------------------------------
                  接口文档   : http://localhost:{}/doc.html
                  健康检查   : http://localhost:{}/api/health
                  数据库账号 : {}
                  数据库密码 : {}
                  上传目录   : {}
                  跨域来源   : {}
                ================================================================
                """,
                port, port,
                dbUsername,
                dbPassword.isBlank() ? "【未配置！见下方提示】" : "已配置",
                uploadDir,
                corsOrigins);
        if (dbPassword.isBlank()) {
            log.warn("""

                    ⚠ 未配置数据库密码，后端可能无法连接 MySQL。
                      请任选一种方式配置后重启：
                        1) 设置环境变量  DB_PASSWORD=你的MySQL密码
                        2) 复制 src/main/resources/application-local.yml.example
                           为 src/main/resources/application-local.yml 并填写 password
                    """);
        }
    }
}
