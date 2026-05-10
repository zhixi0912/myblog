package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "批量删除DTO")
public class BatchDeleteDTO {
    @NotEmpty(message = "ID列表不能为空")
    @Schema(description = "待删除ID列表", required = true)
    private List<Long> ids;
}