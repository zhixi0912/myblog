package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "管理员信息编辑参数")
public class AdminEditDTO {
    // 通用字段（普通管理员可改自己的，超级管理员可改普通管理员的）
    @Schema(description = "管理员ID（必填）")
    @NotNull(message = "管理员ID不能为空")
    private Long id;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "手机号")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式错误")
    private String phone;

    @Schema(description = "邮箱")
    @Email(message = "邮箱格式错误")
    private String email;

    @Schema(description = "个人简介")
    @Size(max = 255, message = "简介长度不超过255字")
    private String intro;

    // 超级管理员专属字段（普通管理员不可改）
    @Schema(description = "状态 0-禁用 1-正常（仅超级管理员可改）")
    private Integer status;

    @Schema(description = "管理员类型（仅超级管理员可改，且不可改为超级管理员）")
    private Integer adminType;
}
