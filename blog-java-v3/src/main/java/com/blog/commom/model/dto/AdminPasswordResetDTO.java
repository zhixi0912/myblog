package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "密码重置参数")
public class AdminPasswordResetDTO {
    // 超级管理员重置他人密码
    @Schema(description = "被重置管理员ID（超级管理员必填）")
    private Long adminId;

    // 普通管理员修改自己密码
    @Schema(description = "原密码（普通管理员必填）")
    @NotBlank(message = "原密码不能为空", groups = SelfReset.class)
    private String oldPassword;

    @Schema(description = "新密码（必填）")
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 18, message = "密码长度需在6-18位")
    @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d).{6,18}$", message = "密码需包含字母和数字")
    private String newPassword;

    // 分组校验
    public interface SelfReset {} // 自改密码
    public interface AdminReset {} // 超级管理员重置他人密码
}
