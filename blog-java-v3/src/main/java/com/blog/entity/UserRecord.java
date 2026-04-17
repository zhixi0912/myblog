package com.blog.entity;

import java.util.Date;
import lombok.Data;

/**
 * 访问记录表
 * @TableName user_record
 */
@Data
public class UserRecord {
    /**
     * 记录ID
     */
    private Long id;

    /**
     * 文章ID NULL=首页
     */
    private Long articleId;

    /**
     * 游客ID NULL=未登录
     */
    private Long userId;

    /**
     * 访问IP
     */
    private String ip;

    /**
     * 设备信息
     */
    private String userAgent;

    /**
     * 访问时间
     */
    private Date createTime;
}