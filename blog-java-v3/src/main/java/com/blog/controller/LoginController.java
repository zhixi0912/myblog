package com.blog.controller;

import com.blog.commom.annotation.RepeatSubmit;
import com.blog.commom.model.dto.LoginDTO;
import com.blog.commom.model.dto.UserSmsLoginDTO;
import com.blog.commom.model.vo.UserLoginVO;
import com.blog.commom.result.Result;
import com.blog.service.AdministratorService;
import com.blog.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Set;


/**
 * <p>
 * 用户表 前端控制器
 * </p>
 *
 * @author 知兮
 * @since 2024-02-03
 */
@RestController
@RequestMapping("/system")
@CrossOrigin(origins = "*")//允许所有来源的请求跨域
@Tag(name = "用户模块")
public class LoginController {
    private final UserService userService;
    @Autowired
    private AdministratorService administratorService;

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

    @PostMapping("/login/sms")
    @Operation(summary = "用户短信验证登录")
    public UserLoginVO smsLogin(@RequestBody @Validated UserSmsLoginDTO userSmsLoginDTO) {
        return userService.smsLogin(userSmsLoginDTO);
    }

}
