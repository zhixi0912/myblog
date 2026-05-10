package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "文章分页查询DTO")
public class ArticlePageQueryDTO {
    @Schema(description = "当前页码", defaultValue = "1")
    private Integer pageNum = 1;

    @Schema(description = "页大小", defaultValue = "10")
    private Integer pageSize = 10;

    @Schema(description = "文章标题（模糊查询）")
    private String title;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "状态 0-草稿 1-已发布")
    private Integer status;

    @Schema(description = "是否置顶 0-否 1-是")
    private Integer isTop;

    @Schema(description = "作者ID")
    private Long authorId;
}
