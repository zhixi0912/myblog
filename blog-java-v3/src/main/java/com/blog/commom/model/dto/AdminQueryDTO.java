package com.blog.commom.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "管理员信息查询参数")
public class AdminQueryDTO {
    /**
     * 搜索关键词：用户名/昵称/手机/邮箱/个人简介
     */
    @Schema(description = "搜索关键词：用户名/昵称/手机/邮箱/个人简介")
    private String keywords;

    @Schema(description = "管理员ID（精确查询）")
    private Long id;

    @Schema(description = "用户名（模糊查询）")
    private String username;

    @Schema(description = "管理员类型 1-超级 2-普通")
    private Integer adminType;

    @Schema(description = "状态 0-禁用 1-正常")
    private Integer status;

    // 分页参数
    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "页大小")
    private Integer pageSize = 10;
}