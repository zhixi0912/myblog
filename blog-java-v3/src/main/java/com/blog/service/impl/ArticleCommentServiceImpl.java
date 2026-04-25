package com.blog.service.impl;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.ArticleCommentDTO;
import com.blog.commom.model.dto.ArticleCommentPageDTO;
import com.blog.commom.model.dto.CommentAuditDTO;
import com.blog.entity.ArticleComment;
import com.blog.mapper.ArticleCommentMapper;
import com.blog.service.ArticleCommentService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class ArticleCommentServiceImpl implements ArticleCommentService {

    @Resource
    private ArticleCommentMapper commentMapper;

    @Override
    public void addComment(ArticleCommentDTO dto) {
        // 参数校验
        if (dto.getArticleId() == null || dto.getUserId() == null || !StringUtils.hasText(dto.getContent())) {
            throw new BusinessException(ResultEnum.PARAM_NOT_COMPLETE);
        }

        // 封装实体
        ArticleComment comment = new ArticleComment();
        BeanUtils.copyProperties(dto, comment);
        comment.setStatus(0); // 默认待审核
        comment.setCreateTime(new Date());
        comment.setUpdateTime(new Date());

        // 保存
        commentMapper.insertSelective(comment);
    }

    @Override
    public PageInfo<ArticleComment, ArticleCommentPageDTO> pageComment(ArticleCommentPageDTO dto) {
        // 分页参数兜底
        int pageNum = dto.getPageNum() == null || dto.getPageNum() <= 0 ? 1 : dto.getPageNum();
        int pageSize = dto.getPageSize() == null || dto.getPageSize() <= 0 ? 10 : dto.getPageSize();
        int start = (pageNum - 1) * pageSize;

//        // 校验必传参数
//        if (dto.getArticleId() == null) {
//            throw new BusinessException(ResultEnum.PARAM_NOT_COMPLETE, "文章ID不能为空");
//        }

        // 查询数据
        List<ArticleComment> list = commentMapper.selectCommentPage(dto, start, pageSize);
        Long total = commentMapper.selectCommentTotal(dto);

        // 补充状态名称
//        list.forEach(comment -> {
//            switch (comment.getStatus()) {
//                case 0: comment.setStatusName("待审核"); break;
//                case 1: comment.setStatusName("已通过"); break;
//                case 2: comment.setStatusName("已拒绝"); break;
//                default: comment.setStatusName("未知");
//            }
//            // 补充用户名（需对接用户模块，此处占位）
//            comment.setUserName("游客" + comment.getUserId());
//        });

        // 封装分页结果
        PageInfo<ArticleComment, ArticleCommentPageDTO> pageInfo = new PageInfo<>(list, total, pageNum, pageSize);
        pageInfo.setParams(dto);
        return pageInfo;
    }

    @Override
    public void auditComment(CommentAuditDTO dto) {
        // 校验参数
        if (dto.getId() == null || dto.getStatus() == null || (dto.getStatus() != 1 && dto.getStatus() != 2)) {
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        }

        // 校验评论存在
        ArticleComment comment = commentMapper.selectByPrimaryKey(dto.getId());
        if (comment == null) {
            throw new BusinessException(ResultEnum.RESULT_DATA_NONE);
        }

        // 更新审核状态
        ArticleComment update = new ArticleComment();
        update.setId(dto.getId());
        update.setStatus(dto.getStatus());
        update.setUpdateTime(new Date());
        commentMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    public void batchAuditComment(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty() || status == null || (status != 1 && status != 2)) {
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        }
        commentMapper.batchAuditComment(ids, status);
    }

    @Override
    public void deleteComment(Long id) {
        if (id == null) {
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        }
        // 校验存在
        if (commentMapper.selectByPrimaryKey(id) == null) {
            throw new BusinessException(ResultEnum.RESULT_DATA_NONE);
        }
        commentMapper.deleteByPrimaryKey(id);
    }

    @Override
    public Long getCommentCount(Long articleId, Integer status) {
        if (articleId == null) {
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        }
        return commentMapper.selectCommentCountByArticleId(articleId, status);
    }
}
