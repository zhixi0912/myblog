package com.blog.commom.interceptor;

import cn.hutool.json.JSONUtil;
import com.blog.commom.util.JwtUtils;
import com.blog.commom.util.UserHolder;
import com.blog.entity.User;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author blogpro
 */
@Slf4j
@Component
public class RefreshTokenInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;
    private final StringRedisTemplate stringRedisTemplate;

    public RefreshTokenInterceptor(JwtUtils jwtUtils, StringRedisTemplate stringRedisTemplate) {
        this.jwtUtils = jwtUtils;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        log.info("进入刷新token拦截器");
        // 1、从请求头中获取token
        String authorizationHeader = request.getHeader("Authorization");
        log.info("拿到的Authorization头: {}", authorizationHeader);
        if (StringUtils.isBlank(authorizationHeader)) {
            log.info("Authorization为空，直接放行");
            return true;
        }
        // 2.解析token
        Claims claims;
        try {
            String token = authorizationHeader.replace("Bearer ", "");
            claims = jwtUtils.parseToken(token);
            if (Objects.isNull(claims)) {
                log.warn("Token解析失败：claims为空");
                return true;
            }
        } catch (Exception e) {
            // 打印错误
            log.error("Token解析失败！！！", e);
            return true;
        }

        // 3.获取用户信息
        Long adminId = claims.get("adminId", Long.class);
        log.info("解析到的userId: {}", adminId);
        String userInfoJson = stringRedisTemplate.opsForValue().get("login:admin:" + adminId);
        log.info("Redis中查到的用户信息: {}", userInfoJson);
        if (StringUtils.isBlank(userInfoJson)) {
            log.warn("Redis中用户信息为空");
            return true;
        }


        // 4.刷新token
//        String refreshToken = jwtUtils.refreshToken(authorizationHeader);
//
//        response.setHeader("Access-Control-Expose-Headers", "Authorization");
//        response.addHeader("Authorization", refreshToken);
        // 4. 重置Redis过期时间
        stringRedisTemplate.expire("login:admin:" + adminId, 30, TimeUnit.MINUTES);
        log.info("Token已刷新，Redis过期时间已重置");

        // 5.将用户信息存入本地线程方便获取
        User user = JSONUtil.toBean(userInfoJson, User.class);
        UserHolder.setInfoByToken(user);
        log.info("用户信息已存入UserHolder: {}", user);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable Exception ex) throws Exception {
        // 清理本地线程
        UserHolder.clear();
    }
}
