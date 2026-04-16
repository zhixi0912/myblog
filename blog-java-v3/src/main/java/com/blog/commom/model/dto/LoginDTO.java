package com.blog.commom.model.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;


/**
 * @author blogpro
 */
@Data
@Schema(description = "登录请求参数")
public class LoginDTO {

    // ====================== 分组校验接口（核心） ======================
    public interface PasswordLogin {}
    public interface WechatLogin {}

    // ====================== 账号密码登录字段 ======================
    @Schema(description = "用户账号（用户名）", example = "admin")
    @NotBlank(message = "账号不能为空", groups = PasswordLogin.class)
    private String userAccount;

    @Schema(description = "用户密码", example = "123456")
    @Size(min = 6, max = 18, message = "密码长度需在6-18位", groups = PasswordLogin.class)
    @NotBlank(message = "密码不能为空", groups = PasswordLogin.class)
    private String password;

    // ====================== 微信登录字段 ======================
    @Schema(description = "微信授权码", example = "021B0YFa123456")
    @NotBlank(message = "微信授权码不能为空", groups = WechatLogin.class)
    private String wxCode;

    // ====================== 登录类型 ======================
    @Schema(description = "登录类型 password/wechat", example = "password", required = true)
    @NotBlank(message = "登录类型不能为空")
    private String type;

    // ====================== 验证码（两种登录都需要） ======================
    @Schema(description = "验证码ID", example = "a1b2c3d4e5f6", required = true)
    @NotBlank(message = "验证码ID不能为空")
    private String captchaId;

    @Schema(description = "验证码内容", example = "8s9k", required = true)
    @NotBlank(message = "验证码不能为空")
    private String captcha;
}
