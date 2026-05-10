package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "评论审核DTO")
public class CommentAuditDTO {
    @NotNull(message = "评论ID不能为空")
    @Schema(description = "评论ID", required = true)
    private Long id;

    @NotNull(message = "审核状态不能为空")
    @Schema(description = "审核状态 1-已通过 2-已拒绝", required = true)
    private Integer status;
}
