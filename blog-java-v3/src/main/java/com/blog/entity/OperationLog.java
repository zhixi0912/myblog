package com.blog.entity;

import java.util.Date;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 操作日志表
 * @TableName operation_log
 */
@Data
@Schema(title = "OperationLog",description = "操作日志")
public class OperationLog {
    /**
     * 日志ID
     */
    private Long id;

    /**
     * 用户类型 1-管理员 2-游客
     */
    private Integer userType;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 操作类型(新增/修改/删除/登录)
     */
    private String operType;

    /**
     * 操作模块(文章/分类/评论)
     */
    private String operModule;

    /**
     * 操作内容描述
     */
    private String operContent;

    /**
     * 操作结果 0-失败 1-成功
     */
    private Integer operResult;

    /**
     * 操作IP
     */
    private String ip;

    /**
     * 设备信息
     */
    private String userAgent;

    /**
     * 操作时间
     */
    private Date createTime;

    // 临时展示字段
    private String userTypeName; // 用户类型名称
    private String operResultName; // 操作结果名称
    private String userName; // 操作人名称（管理员/游客昵称）
}