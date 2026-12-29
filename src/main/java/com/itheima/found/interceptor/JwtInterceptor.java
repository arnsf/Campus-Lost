package com.itheima.found.interceptor;

import com.itheima.found.annotation.PublicApi;
import com.itheima.found.util.JwtUtil;
import com.itheima.found.util.UserContext;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT 拦截器：校验 Authorization: Bearer &lt;token&gt;，解析身份写入 UserContext。
 * <p>
 * 公开接口由控制器方法上的 {@link PublicApi} 注解声明（登录、注册、搜索、详情、分类列表、健康检查），
 * 新增公开接口只需加注解，不必改这里；公开接口携带有效 token 时仍会解析身份，
 * 便于前端判断「是否已登录」并展示个性化按钮。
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

        if (isPublic(handler)) {
            if (hasBearer) {
                try {
                    login(header.substring(7));
                } catch (JwtException | IllegalArgumentException ignored) {
                    // 令牌无效时按匿名访问处理，不影响公开接口的可用性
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

    /** 请求结束后清理线程绑定的登录信息，避免线程复用导致身份串号 */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    /** 解析令牌并把身份写入当前线程的 UserContext */
    private void login(String token) {
        Claims claims = jwtUtil.parseToken(token);
        Long userId = Long.valueOf(claims.getSubject());
        String username = claims.get("username", String.class);
        String role = claims.get("role", String.class);
        UserContext.set(new UserContext.LoginUser(userId, username, role));
    }

    /**
     * 是否公开接口：控制器方法或控制器类上标注了 {@link PublicApi} 即为公开。
     */
    private boolean isPublic(Object handler) {
        if (handler instanceof HandlerMethod handlerMethod) {
            return handlerMethod.hasMethodAnnotation(PublicApi.class)
                    || handlerMethod.getBeanType().isAnnotationPresent(PublicApi.class);
        }
        // 非控制器方法（静态资源、错误页等）不拦截
        return true;
    }

    /** 直接写出 401 响应体，保持与统一响应结构一致 */
    private void writeUnauthorized(HttpServletResponse response) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"未登录或令牌已失效\",\"data\":null}");
    }
}