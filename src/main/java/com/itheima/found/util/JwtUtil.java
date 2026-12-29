package com.itheima.found.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Date;

/**
 * JWT 工具类（jjwt 0.11.5，HS256）。
 * <p>
 * 密钥策略（保证「拉取代码即可运行」且不把密钥写死进仓库）：
 * <ul>
 *   <li>配置了 jwt.secret / 环境变量 JWT_SECRET → 使用配置值；不足 32 字节时自动做 SHA-256 派生</li>
 *   <li>未配置 → 启动时生成一次性随机密钥并打印告警，重启后旧令牌失效（仅建议开发期使用）</li>
 * </ul>
 */
@Slf4j
@Component
public class JwtUtil {

    /** 密钥配置项：可从配置文件或环境变量 JWT_SECRET 注入，为空则使用临时随机密钥 */
    @Value("${jwt.secret:}")
    private String secret;

    /** 令牌有效期（毫秒），默认 24 小时 */
    @Value("${jwt.expire:86400000}")
    private long expire;

    /** 实际参与签名的密钥 */
    @Getter
    private SecretKey secretKey;

    /** 是否使用启动时生成的临时密钥（true 时重启后旧令牌全部失效） */
    @Getter
    private boolean temporarySecret;

    /** 初始化签名密钥：配置了强密钥则直接使用，否则降级为临时密钥或 SHA-256 派生 */
    @PostConstruct
    void init() {
        if (!StringUtils.hasText(secret)) {
            byte[] random = new byte[32];
            new SecureRandom().nextBytes(random);
            this.secretKey = Keys.hmacShaKeyFor(random);
            this.temporarySecret = true;
            log.warn("未配置 JWT 密钥（环境变量 JWT_SECRET），已启用临时随机密钥；服务重启后需要重新登录。"
                    + "生产环境请务必设置 JWT_SECRET 环境变量。");
            return;
        }
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            // HS256 要求密钥至少 256 位，不足时做 SHA-256 派生，避免启动直接失败
            bytes = sha256(bytes);
            log.warn("JWT 密钥长度不足 32 字节，已自动做 SHA-256 派生以满足 HS256 要求，建议配置更强的密钥。");
        }
        this.secretKey = Keys.hmacShaKeyFor(bytes);
    }

    /**
     * 签发令牌：payload 中放入身份 id、登录名与角色
     */
    public String generateToken(Long userId, String username, String role) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("username", username)
                .claim("role", role)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + expire))
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 解析并校验令牌（签名错误 / 过期等会抛出 JwtException）
     */
    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /** 计算 SHA-256 摘要，用于把短密钥派生为满足 HS256 长度要求的密钥 */
    private byte[] sha256(byte[] bytes) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前运行环境不支持 SHA-256", e);
        }
    }
}