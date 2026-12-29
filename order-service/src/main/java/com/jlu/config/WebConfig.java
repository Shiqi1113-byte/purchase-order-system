package com.jlu.config;

import com.jlu.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册门卫
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/login",
                        "/doc.html",
                        "/webjars/**",
                        "/v3/api-docs/**",
                        // ⚡ 追加以下三个“幽灵航班”的白名单 ⚡
                        "/favicon.ico",         // 浏览器每次都会偷偷请求的网页小图标
                        "/error",               // Spring Boot 内部默认的错误转发路径
                        "/swagger-resources/**" // Knife4j 偶尔会请求的内部静态资源
                );
    }
}