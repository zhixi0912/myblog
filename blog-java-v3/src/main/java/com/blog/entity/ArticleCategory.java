package com.blog.entity;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 文章分类表
 * @TableName article_category
 */
@Data
@TableName("article_category")
@Schema(title = "ArticleCategory",description = "文章分类")
public class ArticleCategory {
    /**
     * 分类ID
     */
    private Long id;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 父分类ID 0-顶级分类
     */
    private Long parentId;

    /**
     * 排序号 越小越靠前
     */
    private Integer sort;

    /**
     * 状态 0-禁用 1-启用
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

    /**
     * 创建者
     */
    private Long createdBy;

    /**
     * 分类简介
     */
    private String description;
}