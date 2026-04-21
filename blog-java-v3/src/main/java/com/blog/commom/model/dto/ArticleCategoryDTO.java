package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
@Schema(description = "文章分类新增/编辑DTO")
public class ArticleCategoryDTO {
    @Schema(description = "分类ID（编辑时必填）")
    private Long id;

    @NotBlank(message = "分类名称不能为空")
    @Schema(description = "分类名称", required = true)
    private String name;

    @PositiveOrZero(message = "父分类ID必须≥0")
    @Schema(description = "父分类ID（0=顶级分类）", defaultValue = "0")
    private Long parentId = 0L;

    @Schema(description = "排序号（越小越靠前）", defaultValue = "0")
    private Integer sort = 0;

    @NotNull(message = "状态不能为空")
    @Schema(description = "状态 0-禁用 1-启用", required = true)
    private Integer status;

    @Schema(description = "分类简介")
    private String description;
}