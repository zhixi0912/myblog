package com.blog.entity;

import java.util.Date;
import lombok.Data;

/**
 * 文章收藏表
 * @TableName article_collect
 */
@Data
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