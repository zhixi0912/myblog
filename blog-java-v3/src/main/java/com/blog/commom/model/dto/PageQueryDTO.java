package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "分页查询DTO")
public class PageQueryDTO {
    @Schema(description = "当前页码", defaultValue = "1")
    private Integer pageNum = 1;

    @Schema(description = "页大小", defaultValue = "10")
    private Integer pageSize = 10;

    @Schema(description = "分类名称（模糊查询）")
    private String name;

    @Schema(description = "状态 0-禁用 1-启用")
    private Integer status;
}
