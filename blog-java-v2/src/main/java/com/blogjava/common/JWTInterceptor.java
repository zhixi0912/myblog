package com.blogjava.common;

import cn.hutool.core.util.StrUtil;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.blogjava.entity.Account;
import com.blogjava.exception.CustomerException;
import com.blogjava.service.AdminService;
import com.blogjava.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JWTInterceptor implements HandlerInterceptor {
  @Resource
  AdminService adminService;
  @Resource
  UserService userService;


  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
    // 1,从http请求的header中拿到token
    String token = request.getHeader("token");
    if (StrUtil.isEmpty(token)) {
      // 如果header中没有，就从参数中再拿一次
      token = request.getParameter("token");
    }
    // 2,认证token
    if (StrUtil.isBlank(token)) {
      throw new CustomerException("401", "您无权限操作");
    }
    Account account = null;
    try {
      // 拿到token的载荷数据
      String audience = JWT.decode(token).getAudience().get(0);
      String[] split = audience.split("-");
      String userId = split[0];
      String role = split[1];
      // 根据token解析出来的userid去对应的表查询用户信息
      if ("ADMIN".equals(role)) {
        account = adminService.selectById(userId);
      } else if ("USER".equals(role)) {
        account = userService.selectById(userId);
      }

    } catch (Exception e) {
      throw new CustomerException("401", "您无权限操作");
    }
    if (account == null) {
      throw new CustomerException("401", "您无权限操作");
    }



    try {
      //验证签名
      JWTVerifier jwtVerifier = JWT.require(Algorithm.HMAC256(account.getPassword())).build();
      jwtVerifier.verify(token);
    } catch (Exception e) {
      throw new CustomerException("401", "您无权限操作3");
    }
    return true;
  }
}
