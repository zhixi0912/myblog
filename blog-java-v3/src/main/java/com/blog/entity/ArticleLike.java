package com.blog.entity;

import java.util.Date;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 文章点赞表
 * @TableName article_like
 */
@Data
@Schema(title = "ArticleLike",description = "文章点赞")
public class ArticleLike {
    /**
     * 点赞ID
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
     * 点赞时间
     */
    private Date createTime;
}