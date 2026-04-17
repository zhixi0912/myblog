package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "留言分页查询DTO")
public class MessageBoardPageDTO {
    @Schema(description = "当前页码", defaultValue = "1")
    private Integer pageNum = 1;

    @Schema(description = "页大小", defaultValue = "10")
    private Integer pageSize = 10;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "状态 0-待审核 1-已通过")
    private Integer status;
}
