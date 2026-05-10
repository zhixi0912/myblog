package com.blog.commom.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 管理员登录返回VO（过滤password，包含Token）
 */
@Data // 自动生成getter/setter/toString等
@NoArgsConstructor // 生成public无参构造器（核心）
@AllArgsConstructor // 生成public全参构造器（可选，便于快速创建对象）
@Builder
@Schema(description = "管理员信息VO")
public class AdminVO {
    @Schema(description = "Token（登录返回时用）")
    private String token;

    @Schema(description = "管理员ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "个人简介")
    private String intro;

    @Schema(description = "管理员类型 1-超级 2-普通")
    private Integer adminType;

    @Schema(description = "管理员类型名称")
    private String adminTypeName;

    @Schema(description = "状态 0-禁用 1-正常")
    private Integer status;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "最后登录时间")
    private Date lastLoginTime;

    @Schema(description = "更新时间")
    private Date updateTime;

    @Schema(description = "最后登录ip")
    private String lastLoginIp;
}