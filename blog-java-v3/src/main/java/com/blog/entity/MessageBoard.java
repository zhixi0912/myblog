package com.blog.entity;

import java.util.Date;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 留言板表
 * @TableName message_board
 */
@Data
@Schema(title = "MessageBoard",description = "留言板")
public class MessageBoard {
    /**
     * 留言ID
     */
    private Long id;

    /**
     * 游客ID
     */
    private Long userId;

    /**
     * 父留言ID 0-顶级
     */
    private Long parentId;

    /**
     * 留言内容
     */
    private String content;

    /**
     * 状态 0-待审核 1-已通过
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}