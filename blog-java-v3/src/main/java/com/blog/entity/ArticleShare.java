package com.blog.entity;

import java.util.Date;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 文章分享表
 * @TableName article_share
 */
@Data
@Schema(title = "ArticleShare",description = "文章分享")
public class ArticleShare {
    /**
     * 分享ID
     */
    private Long id;

    /**
     * 文章ID
     */
    private Long articleId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 分享平台
     */
    private String platform;

    /**
     * 分享时间
     */
    private Date createTime;
}