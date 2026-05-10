package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "评论新增/回复DTO")
public class ArticleCommentDTO {
    @NotNull(message = "文章ID不能为空")
    @Schema(description = "文章ID", required = true)
    private Long articleId;

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "游客ID", required = true)
    private Long userId;

    @Schema(description = "父评论ID 0-顶级", defaultValue = "0")
    private Long parentId = 0L;

    @NotBlank(message = "评论内容不能为空")
    @Schema(description = "评论内容", required = true)
    private String content;
}
