package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "密码重置参数")
public class AdminPasswordResetDTO {

    // ====================== 超级管理员重置用 ======================
    public interface AdminReset {}

    @Schema(description = "被重置的管理员ID（超级管理员重置时必填）")
    @NotNull(message = "管理员ID不能为空", groups = AdminReset.class)
    private Long adminId;

    // ====================== 普通管理员自己修改用 ======================
    public interface SelfReset {}

    @Schema(description = "原密码（自己修改时必填）")
    @NotBlank(message = "原密码不能为空", groups = SelfReset.class)
    private String oldPassword;

    @Schema(description = "新密码（自己修改时必填）")
    @NotBlank(message = "新密码不能为空", groups = SelfReset.class)
    private String newPassword; // 这个保留，给 SelfReset 用
}