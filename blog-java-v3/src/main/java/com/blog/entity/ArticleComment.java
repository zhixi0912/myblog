package com.blog.entity;

import java.util.Date;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 文章评论表
 * @TableName article_comment
 */
@Data
@Schema(title = "ArticleComment",description = "文章评论")
public class ArticleComment {
    /**
     * 评论ID
     */
    private Long id;

    /**
     * 文章ID
     */
    private Long articleId;

    /**
     * 游客ID
     */
    private Long userId;

    /**
     * 父评论ID 0-顶级
     */
    private Long parentId;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 状态 0-待审核 1-已通过 2-已拒绝
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    private String articleTitle;
}