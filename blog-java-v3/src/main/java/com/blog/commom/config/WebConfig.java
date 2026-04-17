package com.blog.commom.config;

import com.blog.commom.interceptor.AccessLimitInterceptor;
import com.blog.commom.interceptor.LoginInterceptor;
import com.blog.commom.interceptor.RefreshTokenInterceptor;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final RefreshTokenInterceptor refreshTokenInterceptor;
    private final LoginInterceptor loginInterceptor;
    private final AccessLimitInterceptor accessLimitInterceptor;

    public WebConfig(RefreshTokenInterceptor refreshTokenInterceptor,
                     LoginInterceptor loginInterceptor,
                     AccessLimitInterceptor accessLimitInterceptor) {
        this.refreshTokenInterceptor = refreshTokenInterceptor;
        this.loginInterceptor = loginInterceptor;
        this.accessLimitInterceptor = accessLimitInterceptor;
    }

    // 刷新拦截器：必须拦截所有请求！！！不能排除任何接口！！！
    @Override
    public void addInterceptors(@NotNull InterceptorRegistry registry) {
        // ====================== 关键 1 ======================
        // 刷新Token拦截器：拦截所有请求，绝不排除！！！
        registry.addInterceptor(refreshTokenInterceptor)
                .addPathPatterns("/**")  // 所有请求都走刷新
                .order(0);  // 最高优先级，第一个执行

        // ====================== 关键 2 ======================
        // 登录拦截器：只拦截需要登录的接口
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                // 放行：登录、注册、验证码
                .excludePathPatterns(
                        "/user/login",
                        "/user/register",
                        "/captcha/**",
                        "/test/**",
                        "/doc.html",
                        "/webjars/**",
                        "/swagger-resources/**",
                        "/v3/**",
                        "/favicon.ico"
                )
                .order(1);  // 第二个执行

        // 限流拦截器
        registry.addInterceptor(accessLimitInterceptor)
                .addPathPatterns("/**")
                .order(2);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("*");
    }
}