package com.blog.entity;

import java.util.Date;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 文章收藏表
 * @TableName article_collect
 */
@Data
@Schema(title = "ArticleCollect",description = "文章收藏")
public class ArticleCollect {
    /**
     * 收藏ID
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
     * 收藏时间
     */
    private Date createTime;
}