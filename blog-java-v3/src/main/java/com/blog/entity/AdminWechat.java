package com.blog.entity;

import java.util.Date;
import lombok.Data;

/**
 * 微信账号绑定表（关联管理员/访客）
 * @TableName admin_wechat
 */
@Data
public class AdminWechat {
    /**
     * 主键
     */
    private Long id;

    /**
     * 管理员ID（关联admin表）
     */
    private Long adminId;

    /**
     * 访客ID（关联user表）
     */
    private Long userId;

    /**
     * 微信openid（唯一）
     */
    private String openid;

    /**
     * 微信unionid（多公众号/小程序共用）
     */
    private String unionid;

    /**
     * 微信昵称
     */
    private String nickname;

    /**
     * 微信头像
     */
    private String avatar;

    /**
     * 绑定时间
     */
    private Date createTime;
}