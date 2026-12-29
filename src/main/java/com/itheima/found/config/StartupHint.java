package com.itheima.found.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 启动提示：在应用启动完成时把端口、接口文档地址、数据库与上传目录等
 * 关键运行信息一次性打印到控制台，便于首次运行或换环境时快速确认配置是否正确。
 */
@Slf4j
@Component
public class StartupHint implements ApplicationRunner {

    /** 服务端口，用于拼接文档与健康检查地址 */
    @Value("${server.port:8080}")
    private String port;

    /** 数据库账号（仅打印账号，密码只判断是否配置） */
    @Value("${spring.datasource.username:root}")
    private String dbUsername;

    /** 数据库密码：留空说明未配置，启动时给出配置指引 */
    @Value("${spring.datasource.password:}")
    private String dbPassword;

    /** 图片上传目录（相对路径相对于工程运行目录） */
    @Value("${file.upload-dir:./upload}")
    private String uploadDir;

    /** 跨域来源白名单 */
    @Value("${app.cors.allowed-origins:*}")
    private String corsOrigins;

    @Override
    public void run(ApplicationArguments args) {
        // 启动横幅：集中展示运行期关键信息（密码只显示是否已配置）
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
        // 数据库密码未配置时给出两种配置方式，避免启动后连不上 MySQL 却无从排查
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