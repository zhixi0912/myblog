package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "留言新增DTO")
public class MessageBoardDTO {
    @NotNull(message = "用户ID不能为空")
    @Schema(description = "游客ID", required = true)
    private Long userId;

    @Schema(description = "父留言ID 0-顶级", defaultValue = "0")
    private Long parentId = 0L;

    @NotBlank(message = "留言内容不能为空")
    @Schema(description = "留言内容", required = true)
    private String content;
}
