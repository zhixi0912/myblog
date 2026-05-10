package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "评论批量审核DTO")
public class CommentUpdateDTO {
    @NotBlank(message = "评论ID不能为空，多个用英文逗号分隔")
    @Schema(description = "评论ID，多个用,分隔 例如：1,2,3", requiredMode = Schema.RequiredMode.REQUIRED)
    private String ids;

    @NotNull(message = "审核状态不能为空")
    @Schema(description = "状态 1-通过 2-拒绝", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer status;
}
