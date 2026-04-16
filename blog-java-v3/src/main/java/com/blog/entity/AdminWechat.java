package com.blog.entity;

import java.util.Date;
import lombok.Data;

/**
 * 管理员微信关联表
 * @TableName admin_wechat
 */
@Data
public class AdminWechat {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 管理员ID
     */
    private Long adminId;

    /**
     * 微信openid
     */
    private String openid;

    /**
     * 微信unionid
     */
    private String unionid;

    /**
     * 绑定时间
     */
    private Date bindTime;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}