package com.blog.controller;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.ArticleInteractDTO;
import com.blog.commom.model.dto.ArticleShareDTO;
import com.blog.commom.result.Result;
import com.blog.entity.ArticleCollect;
import com.blog.service.ArticleInteractService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/interact")
@Tag(name = "文章互动", description = "点赞/收藏/分享接口")
@Slf4j
@CrossOrigin
public class ArticleInteractController {

    @Resource
    private ArticleInteractService interactService;

    @PostMapping("/like")
    @Operation(summary = "点赞/取消点赞", description = "切换文章点赞状态")
    public Result<?> likeArticle(@Valid @RequestBody ArticleInteractDTO dto) {
        try {
            interactService.likeArticle(dto);
            return Result.success("操作成功");
        } catch (BusinessException e) {
            log.error("点赞操作异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("点赞操作系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @PostMapping("/collect")
    @Operation(summary = "收藏/取消收藏", description = "切换文章收藏状态")
    public Result<?> collectArticle(@Valid @RequestBody ArticleInteractDTO dto) {
        try {
            interactService.collectArticle(dto);
            return Result.success("操作成功");
        } catch (BusinessException e) {
            log.error("收藏操作异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("收藏操作系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @PostMapping("/share")
    @Operation(summary = "分享文章", description = "记录文章分享行为")
    public Result<?> shareArticle(@Valid @RequestBody ArticleShareDTO dto) {
        try {
            interactService.shareArticle(dto);
            return Result.success("分享成功");
        } catch (BusinessException e) {
            log.error("分享操作异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("分享操作系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @GetMapping("/collect/list/{userId}")
    @Operation(summary = "查询用户收藏列表", description = "分页查询用户收藏的文章")
    public Result<PageInfo<ArticleCollect, ArticleInteractDTO>> getUserCollectList(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            PageInfo<ArticleCollect, ArticleInteractDTO> pageInfo = interactService.getUserCollectList(userId, pageNum, pageSize);
            return Result.success(pageInfo);
        } catch (BusinessException e) {
            log.error("查询收藏列表异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("查询收藏列表系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @GetMapping("/like/count/{articleId}")
    @Operation(summary = "查询文章点赞数", description = "获取文章总点赞数")
    public Result<Long> getLikeCount(@PathVariable Long articleId) {
        try {
            Long count = interactService.getLikeCount(articleId);
            return Result.success(count);
        } catch (BusinessException e) {
            log.error("查询点赞数异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("查询点赞数系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @GetMapping("/collect/count/{articleId}")
    @Operation(summary = "查询文章收藏数", description = "获取文章总收藏数")
    public Result<Long> getCollectCount(@PathVariable Long articleId) {
        try {
            Long count = interactService.getCollectCount(articleId);
            return Result.success(count);
        } catch (BusinessException e) {
            log.error("查询收藏数异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("查询收藏数系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @GetMapping("/share/count/{articleId}")
    @Operation(summary = "查询文章分享数", description = "获取文章总分享数")
    public Result<Long> getShareCount(@PathVariable Long articleId) {
        try {
            Long count = interactService.getShareCount(articleId);
            return Result.success(count);
        } catch (BusinessException e) {
            log.error("查询分享数异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("查询分享数系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }
}
