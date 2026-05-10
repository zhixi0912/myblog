package com.blog.commom.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
@Schema(description = "文章VO")
public class ArticleVO {
    @Schema(description = "文章ID")
    private Long id;

    @Schema(description = "文章标题")
    private String title;

    @Schema(description = "文章摘要")
    private String summary;

    @Schema(description = "文章封面")
    private String cover;

    @Schema(description = "分类ID")
    private String categoryId;

    @Schema(description = "分类名称（补充字段）")
    private String categoryName;

    @Schema(description = "作者ID")
    private Long authorId;

    @Schema(description = "作者名称（补充字段）")
    private String authorName;

    @Schema(description = "浏览量")
    private Integer viewCount;

    @Schema(description = "评论数")
    private Integer commentCount;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "收藏数")
    private Integer collectCount;

    @Schema(description = "分享数")
    private Integer shareCount;

    @Schema(description = "状态 0-草稿 1-已发布")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "是否置顶 0-否 1-是")
    private Integer isTop;

    @Schema(description = "置顶名称")
    private String isTopName;

    @Schema(description = "发布时间")
    private Date publishTime;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新时间")
    private Date updateTime;

    // 文章内容（详情页返回，列表页不返回）
    @Schema(description = "文章内容（仅详情页返回）")
    private String content;

}
