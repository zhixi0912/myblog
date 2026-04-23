package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "文件上传返回信息")
public class FileInfoDTO {
    @Schema(description = "文件名称（OSS存储名）")
    private String name;

    @Schema(description = "文件URL")
    private String url;

    // 以下为扩展字段（前端可选使用）
    @Schema(description = "文件大小（字节）")
    private Long size;

    @Schema(description = "文件类型")
    private String type;
}
