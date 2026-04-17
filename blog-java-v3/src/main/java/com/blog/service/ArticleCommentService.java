package com.blog.service;

import com.blog.entity.ArticleComment;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.ArticleCommentDTO;
import com.blog.commom.model.dto.ArticleCommentPageDTO;
import com.blog.commom.model.dto.CommentAuditDTO;

import java.util.List;

public interface ArticleCommentService {
    /** 新增评论 */
    void addComment(ArticleCommentDTO dto);

    /** 分页查询评论 */
    PageInfo<ArticleComment, ArticleCommentPageDTO> pageComment(ArticleCommentPageDTO dto);

    /** 审核评论 */
    void auditComment(CommentAuditDTO dto);

    /** 批量审核评论 */
    void batchAuditComment(List<Long> ids, Integer status);

    /** 删除评论 */
    void deleteComment(Long id);

    /** 查询文章评论数 */
    Long getCommentCount(Long articleId, Integer status);
}
