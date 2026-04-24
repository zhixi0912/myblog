package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 普通访客注册DTO（支持手机号/邮箱作为账号）
 */
@Data
@Schema(description = "用户注册参数")
public class UserRegisterDTO {
    @NotBlank(message = "账号不能为空")
    @Schema(description = "注册账号（手机号/邮箱二选一）")
    private String account; // 统一接收手机号/邮箱，代码内做格式校验

    @NotBlank(message = "验证码不能为空")
    @Schema(description = "短信/邮箱验证码")
    private String captcha;

    @NotBlank(message = "昵称不能为空")
    @Schema(description = "用户昵称")
    private String nickname;

    @NotBlank(message = "密码不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9_@#$%^&*]{6,16}$", message = "密码需为6-16位字母/数字/特殊字符(_@#$%^&*)")
    @Schema(description = "登录密码")
    private String password;

    @Schema(description = "微信openid（微信快捷注册时选填）")
    private String openid;

    @Schema(description = "微信头像（微信快捷注册时选填）")
    private String avatar;
}