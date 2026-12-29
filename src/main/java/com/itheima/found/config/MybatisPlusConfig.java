package com.itheima.found.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置：开启 Mapper 接口扫描，并注册分页插件。
 * <p>
 * 分页插件按 MySQL 方言生成 LIMIT 语句，是各 Service 分页查询能正常返回
 * total / current / size 的前提。
 */
@Configuration
@MapperScan("com.itheima.found.mapper")
public class MybatisPlusConfig {

    /** 注册分页内部拦截器（MySQL 方言） */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}