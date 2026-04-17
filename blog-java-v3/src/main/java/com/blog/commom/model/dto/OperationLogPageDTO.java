package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
@Schema(description = "操作日志分页查询DTO")
public class OperationLogPageDTO {
    @Schema(description = "当前页码", defaultValue = "1")
    private Integer pageNum = 1;

    @Schema(description = "页大小", defaultValue = "10")
    private Integer pageSize = 10;

    @Schema(description = "用户类型 1-管理员 2-游客（可选）")
    private Integer userType;

    @Schema(description = "用户ID（可选）")
    private Long userId;

    @Schema(description = "操作模块（可选，如：article/comment）")
    private String operModule;

    @Schema(description = "操作类型（可选，如：add/update/delete）")
    private String operType;

    @Schema(description = "操作结果 0-失败 1-成功（可选）")
    private Integer operResult;

    @Schema(description = "开始时间（yyyy-MM-dd HH:mm:ss，可选）")
    private Date startTime;

    @Schema(description = "结束时间（yyyy-MM-dd HH:mm:ss，可选）")
    private Date endTime;
}