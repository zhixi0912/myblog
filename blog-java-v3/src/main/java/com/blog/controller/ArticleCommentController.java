package com.blog.controller;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.ArticleCommentDTO;
import com.blog.commom.model.dto.ArticleCommentPageDTO;
import com.blog.commom.model.dto.CommentAuditDTO;
import com.blog.commom.result.Result;
import com.blog.entity.ArticleComment;
import com.blog.service.ArticleCommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("/comment")
@Tag(name = "评论管理", description = "文章评论增删改查、审核接口")
@Slf4j
@CrossOrigin
public class ArticleCommentController {

    @Resource
    private ArticleCommentService commentService;

    @PostMapping("/add")
    @Operation(summary = "新增评论", description = "用户发布文章评论/回复")
    public Result<?> addComment(@Valid @RequestBody ArticleCommentDTO dto) {
        try {
            commentService.addComment(dto);
            return Result.success("评论发布成功，等待审核");
        } catch (BusinessException e) {
            log.error("新增评论异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("新增评论系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询评论", description = "按文章ID、用户ID、状态筛选评论")
    public Result<PageInfo<ArticleComment, ArticleCommentPageDTO>> pageComment(ArticleCommentPageDTO dto) {
        try {
            PageInfo<ArticleComment, ArticleCommentPageDTO> pageInfo = commentService.pageComment(dto);
            return Result.success(pageInfo);
        } catch (BusinessException e) {
            log.error("分页查询评论异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("分页查询评论系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @PostMapping("/audit")
    @Operation(summary = "审核评论", description = "审核单条评论（1-通过 2-拒绝）")
    public Result<?> auditComment(@Valid @RequestBody CommentAuditDTO dto) {
        try {
            commentService.auditComment(dto);
            String msg = dto.getStatus() == 1 ? "评论审核通过" : "评论审核拒绝";
            return Result.success(msg);
        } catch (BusinessException e) {
            log.error("审核评论异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("审核评论系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @PostMapping("/batch-audit")
    @Operation(summary = "批量审核评论", description = "批量审核评论（1-通过 2-拒绝）")
    public Result<?> batchAuditComment(@RequestParam List<Long> ids, @RequestParam Integer status) {
        try {
            commentService.batchAuditComment(ids, status);
            String msg = status == 1 ? "评论批量审核通过" : "评论批量审核拒绝";
            return Result.success(msg);
        } catch (BusinessException e) {
            log.error("批量审核评论异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("批量审核评论系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除评论", description = "删除单条评论")
    public Result<?> deleteComment(@PathVariable Long id) {
        try {
            commentService.deleteComment(id);
            return Result.success("评论删除成功");
        } catch (BusinessException e) {
            log.error("删除评论异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("删除评论系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @GetMapping("/count/{articleId}")
    @Operation(summary = "查询文章评论数", description = "按状态查询文章评论数（不传status查全部）")
    public Result<Long> getCommentCount(@PathVariable Long articleId, @RequestParam(required = false) Integer status) {
        try {
            Long count = commentService.getCommentCount(articleId, status);
            return Result.success(count);
        } catch (BusinessException e) {
            log.error("查询评论数异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("查询评论数系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }
}
