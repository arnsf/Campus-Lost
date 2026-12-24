package com.itheima.found.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记无需登录即可访问的接口。
 * <p>
 * 由 JwtInterceptor 扫描控制器方法上的本注解来决定是否放行，
 * 新增公开接口时只需加注解，无需改动拦截器代码。
 */
@Documented
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface PublicApi {
}
