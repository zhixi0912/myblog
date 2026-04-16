package com.blog.commom.model.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理员登录返回VO（过滤password，包含Token）
 */
@Data
@Builder
public class AdminLoginVO {
    // Token令牌
    private String token;
    // 管理员ID
    private Long id;
    // 用户名
    private String username;
    // 昵称
    private String nickname;
    // 头像
    private String avatar;
    // 管理员类型
    private Integer adminType;
    // 状态
    private Integer status;
    // 创建时间
    private LocalDateTime createTime;
}