package com.blog.entity;

import java.util.Date;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 访问记录表
 * @TableName user_record
 */
@Data
@Schema(title = "UserRecord",description = "访问记录")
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

    // 临时展示字段
    private String articleTitle; // 文章标题（关联文章表）
    private String userName;     // 游客昵称（关联用户表）
}