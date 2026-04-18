package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@Schema(description = "访问记录分页查询DTO")
public class UserRecordPageDTO {
    @Schema(description = "当前页码", defaultValue = "1")
    private Integer pageNum = 1;

    @Schema(description = "页大小", defaultValue = "10")
    private Integer pageSize = 10;

    @Schema(description = "文章ID（可选）")
    private Long articleId;

    @Schema(description = "游客ID（可选）")
    private Long userId;

    @Schema(description = "访问IP（模糊查询，可选）")
    private String ip;

    @Schema(description = "开始时间（yyyy-MM-dd HH:mm:ss，可选）")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @Schema(description = "结束时间（yyyy-MM-dd HH:mm:ss，可选）")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
}
