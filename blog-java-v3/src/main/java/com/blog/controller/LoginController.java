package com.blog.controller;

import com.blog.commom.annotation.RepeatSubmit;
import com.blog.commom.model.dto.LoginDTO;
import com.blog.commom.model.dto.UserSmsLoginDTO;
import com.blog.commom.model.vo.TokenVO;
import com.blog.commom.model.vo.UserLoginVO;
import com.blog.commom.result.Result;
import com.blog.commom.util.JwtUtils;
import com.blog.service.AdministratorService;
import com.blog.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;


/**
 * <p>
 * 用户表 前端控制器
 * </p>
 *
 * @author 知兮
 * @since 2024-02-03
 */
@RestController
@CrossOrigin(origins = "*")//允许所有来源的请求跨域
@Tag(name = "登录模块")
public class LoginController {
    private final UserService userService;

    @Autowired
    private AdministratorService administratorService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private JwtUtils jwtUtils;

    public LoginController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    @RepeatSubmit(interval = 5000)
    @Operation(summary = "用户账密登录")
    public Result login(@RequestBody @Validated LoginDTO dto, BindingResult result) {
        // 基础校验
        if (result.hasErrors()) {
            String msg = result.getFieldError().getDefaultMessage();
            return Result.error(msg);
        }

        // 动态分组校验
        Set<Class<?>> groups = new HashSet<>();
        if ("password".equals(dto.getType())) {
            groups.add(LoginDTO.PasswordLogin.class);
        } else if ("wechat".equals(dto.getType())) {
            groups.add(LoginDTO.WechatLogin.class);
        } else if ("sms".equals(dto.getType())) { // 预留短信登录
            groups.add(LoginDTO.SmsLogin.class);
        }

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<LoginDTO>> violations = validator.validate(dto, groups.toArray(new Class[0]));

        if (!violations.isEmpty()) {
            return Result.error(violations.iterator().next().getMessage());
        }

        // ===================== 核心分发 =====================
        if ("password".equals(dto.getType())) {
            // 账号密码 → 管理员登录
            return administratorService.login(dto);
        } else if ("wechat".equals(dto.getType())) {
            // 微信登录 → 用户/管理员统一处理
            return userService.loginByWechat(dto);
        } else {
            return Result.error("不支持的登录类型");
        }
    }

    /**
     * 短信验证码登录
     * @param userSmsLoginDTO
     * @return
     */
    @PostMapping("/login/sms")
    @Operation(summary = "用户短信验证登录")
    public Result smsLogin(@RequestBody @Validated UserSmsLoginDTO userSmsLoginDTO) {
        TokenVO vo = userService.smsLogin(userSmsLoginDTO);
        return Result.success(vo);
    }

    @GetMapping("/logout")
    @Operation(summary = "退出登录")
    public Result logout(HttpServletRequest request) {
        // 1. 从请求头获取Token
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return Result.error("Token不存在，无需退出");
        }
        String token = authorization.substring("Bearer ".length());

        // 2. 校验Token有效性（无效Token直接返回成功）
        if (!jwtUtils.validateToken(token)) {
            return Result.success("退出成功");
        }

        // 3. 解析Token获取用户类型（admin/普通用户）
        String subject = jwtUtils.getSubjectFromToken(token);
        String userIdKey = "adminId"; // 管理员Token存储的是adminId
        if ("user".equals(subject)) {
            userIdKey = "userId"; // 普通用户Token存储的是userId
        }

        // 4. 解析Token中的用户ID（用于构建Redis黑名单Key）
        Long userId = jwtUtils.parseToken(token).get(userIdKey, Long.class);
        if (Objects.isNull(userId)) {
            return Result.error("Token解析失败");
        }

        // 5. 核心：将Token加入Redis黑名单（有效期和Token剩余过期时间一致）
        long expireTime = jwtUtils.parseToken(token).getExpiration().getTime() - System.currentTimeMillis();
        String blacklistKey = "token:blacklist:" + token;
        stringRedisTemplate.opsForValue().set(blacklistKey, "1", expireTime, TimeUnit.MILLISECONDS);

        // 6. 可选：清理用户登录状态缓存（如果有）
        String loginStatusKey = "login:status:" + subject + ":" + userId;
        stringRedisTemplate.delete(loginStatusKey);

        return Result.success("退出登录成功");
    }
}
