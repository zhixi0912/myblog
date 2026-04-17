package com.blog.mapper;

import com.blog.commom.model.dto.ArticleCommentPageDTO;
import com.blog.entity.ArticleComment;
import io.lettuce.core.dynamic.annotation.Param;

import java.util.List;

/**
* @author 38289
* @description 针对表【article_comment(文章评论表)】的数据库操作Mapper
* @createDate 2026-04-17 11:24:24
* @Entity com.blog.entity.ArticleComment
*/
public interface ArticleCommentMapper {

    int deleteByPrimaryKey(Long id);

    int insert(ArticleComment record);

    int insertSelective(ArticleComment record);

    ArticleComment selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(ArticleComment record);

    int updateByPrimaryKey(ArticleComment record);

    // 分页查询
    List<ArticleComment> selectCommentPage(
            @Param("dto") ArticleCommentPageDTO dto,
            @Param("start") Integer start,
            @Param("pageSize") Integer pageSize);

    // 查询总数
    Long selectCommentTotal(@Param("dto") ArticleCommentPageDTO dto);

    // 批量审核
    int batchAuditComment(@Param("ids") List<Long> ids, @Param("status") Integer status);

    // 查询文章评论数（按状态）
    Long selectCommentCountByArticleId(@Param("articleId") Long articleId, @Param("status") Integer status);
}
