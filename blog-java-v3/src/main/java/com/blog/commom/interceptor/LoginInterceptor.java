package com.blog.commom.interceptor;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.TokenOverdueException;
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

/**
 * @author blogpro
 */
@Component
@Slf4j
public class LoginInterceptor implements HandlerInterceptor {

    // 1. 注入Redis模板，用于校验Token黑名单
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        log.info("进入登录拦截器");

        // ============ 新增：第一步校验Token是否在黑名单（已退出登录） ============
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring("Bearer ".length());
            // 构建黑名单Key（和退出接口的Key保持一致）
            String blacklistKey = "token:blacklist:" + token;
            // 如果Token在黑名单中，直接抛出过期异常
            if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(blacklistKey))) {
                log.info("Token已加入黑名单（用户已退出）");
                throw new TokenOverdueException(ResultEnum.PERMISSION_EXPIRE);
            }
        }

        // ============ 原有逻辑：校验用户是否存在 ============
        User user = UserHolder.getInfoByToken();
        if (Objects.isNull(user)) {
            log.info("过期异常");
            throw new TokenOverdueException(ResultEnum.PERMISSION_EXPIRE);
        }

        log.info("放行");
        return true;
    }
}