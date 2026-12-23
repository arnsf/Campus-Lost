package com.itheima.found.interceptor;

import com.itheima.found.util.JwtUtil;
import com.itheima.found.util.UserContext;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT 拦截器：校验 Authorization: Bearer <token>，解析用户写入 UserContext。
 * 公开读接口（GET /api/items、GET /api/items/{id}）允许匿名访问，携带有效 token 时仍解析身份。
 */
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行跨域预检请求
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        String header = request.getHeader("Authorization");
        boolean hasBearer = header != null && header.startsWith("Bearer ");

        // 公开读接口：无 token 或 token 无效均按匿名放行
        if (isPublicRead(request)) {
            if (hasBearer) {
                try {
                    login(header.substring(7));
                } catch (JwtException | IllegalArgumentException ignored) {
                    // 匿名访问
                }
            }
            return true;
        }

        if (!hasBearer) {
            writeUnauthorized(response);
            return false;
        }
        try {
            login(header.substring(7));
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            writeUnauthorized(response);
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private void login(String token) {
        Claims claims = jwtUtil.parseToken(token);
        Long userId = Long.valueOf(claims.getSubject());
        String username = claims.get("username", String.class);
        String role = claims.get("role", String.class);
        UserContext.set(new UserContext.LoginUser(userId, username, role));
    }

    /**
     * 公开读接口：GET /api/items、GET /api/items/{id}、GET /api/categories
     */
    private boolean isPublicRead(HttpServletRequest request) {
        if (!HttpMethod.GET.matches(request.getMethod())) {
            return false;
        }
        String path = request.getRequestURI();
        return "/api/items".equals(path)
                || path.matches("/api/items/\\d+")
                || "/api/categories".equals(path);
    }

    private void writeUnauthorized(HttpServletResponse response) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"未登录或令牌已失效\",\"data\":null}");
    }
}
