package com.blog.commom.config;

import com.blog.commom.interceptor.AccessLimitInterceptor;
import com.blog.commom.interceptor.LoginInterceptor;
import com.blog.commom.interceptor.RefreshTokenInterceptor;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.Formatter;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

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

    // ====================== 新增：解决日期空字符串转换问题 ======================
    @Bean
    public Formatter<Date> dateFormatter() {
        return new Formatter<Date>() {
            // 日期格式：支持 yyyy-MM-dd HH:mm:ss
            private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            @Override
            public Date parse(String text, Locale locale) throws ParseException {
                // 空字符串 / 空值 → 直接返回 null，不报错
                if (text == null || text.trim().isEmpty()) {
                    return null;
                }
                return sdf.parse(text);
            }

            @Override
            public String print(Date date, Locale locale) {
                return sdf.format(date);
            }
        };
    }
}