package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Date;

@Data
@Schema(description = "文章新增/编辑DTO")
public class ArticleDTO {
    @Schema(description = "文章ID（编辑时必填）")
    private Long id;

    @NotBlank(message = "文章标题不能为空")
    @Schema(description = "文章标题", required = true)
    private String title;

    @Schema(description = "文章摘要")
    private String summary;

    @NotBlank(message = "文章内容不能为空")
    @Schema(description = "文章内容", required = true)
    private String content;

    @Schema(description = "文章封面")
    private String cover;

    @NotNull(message = "分类ID不能为空")
    @Schema(description = "分类ID", required = true)
    private Long categoryId;

    @NotNull(message = "作者ID不能为空")
    @Schema(description = "作者ID(管理员)", required = true)
    private Long authorId;

    @NotNull(message = "状态不能为空")
    @Schema(description = "状态 0-草稿 1-已发布", required = true)
    private Integer status;

    @Schema(description = "是否置顶 0-否 1-是", defaultValue = "0")
    private Integer isTop = 0;

    @Schema(description = "发布时间（状态为已发布时必填）")
    private Date publishTime;
}
