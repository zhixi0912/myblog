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

    // ====================== 分组校验接口（扩展版） ======================
    /** 账号密码登录分组 */
    public interface PasswordLogin {}
    /** 微信登录分组 */
    public interface WechatLogin {}
    /** 短信登录分组（预留，兼容现有架构） */
    public interface SmsLogin {}

    // ====================== 账号密码登录字段 ======================
    @Schema(description = "用户账号（用户名），仅账密登录必填", example = "admin")
    @NotBlank(message = "账号不能为空", groups = PasswordLogin.class)
    @Pattern(regexp = "^[a-zA-Z0-9_]{4,20}$", message = "账号只能由字母、数字、下划线组成，长度4-20位", groups = PasswordLogin.class)
    private String username;

    @Schema(description = "用户密码，仅账密登录必填", example = "123456")
    @NotBlank(message = "密码不能为空", groups = PasswordLogin.class)
    @Size(min = 6, max = 18, message = "密码长度需在6-18位", groups = PasswordLogin.class)
    // 可选：密码复杂度校验（企业级建议）
//    @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d).{6,18}$", message = "密码需包含字母和数字", groups = PasswordLogin.class)
    @Pattern(regexp = "^(?=.*\\d).{6,18}$", message = "密码需包含数字", groups = PasswordLogin.class)
    private String password;

    // ====================== 微信登录字段 ======================
    @Schema(description = "微信授权码（code），仅微信登录必填", example = "021B0YFa123456")
    @NotBlank(message = "微信授权码不能为空", groups = WechatLogin.class)
    @Size(min = 10, max = 32, message = "微信授权码格式错误", groups = WechatLogin.class)
    private String wxCode;

    // ====================== 登录类型（核心校验） ======================
    @Schema(description = "登录类型：password（账密）/wechat（微信）/sms（短信）", example = "password", required = true)
    @NotBlank(message = "登录类型不能为空")
    @Pattern(regexp = "^(password|wechat|sms)$", message = "登录类型仅支持 password/wechat/sms")
    private String type;

    // ====================== 验证码字段（仅账密登录必填） ======================
    @Schema(description = "验证码ID，仅账密登录必填", example = "a1b2c3d4e5f6")
    @NotBlank(message = "验证码ID不能为空", groups = PasswordLogin.class)
    private String captchaId;

    @Schema(description = "验证码内容，仅账密登录必填", example = "8s9k")
    @NotBlank(message = "验证码不能为空", groups = PasswordLogin.class)
    @Size(min = 4, max = 6, message = "验证码长度需在4-6位", groups = PasswordLogin.class)
    private String captcha;
}