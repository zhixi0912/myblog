package com.blog.commom.interceptor;

import com.blog.commom.util.UserHolder;
import com.blog.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Objects;

@Component
@Slf4j
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        log.info("进入登录拦截器");

        // 1. 判断是否登录
        User user = UserHolder.getInfoByToken();
        if (Objects.isNull(user)) {
            log.info("登录状态过期！");
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"登录状态过期！\",\"data\":null}");
            return false;
        }

        // 2. 判断Token是否在黑名单（退出登录）
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring("Bearer ".length());
            String blacklistKey = "token:blacklist:" + token;
            if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(blacklistKey))) {
                log.info("Token已退出登录");
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"msg\":\"登录状态过期！\",\"data\":null}");
                return false;
            }
        }

        log.info("拦截器放行");
        return true;
    }
}