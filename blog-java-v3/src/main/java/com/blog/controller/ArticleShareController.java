package com.blog.controller;

import com.blog.commom.result.Result;
import com.blog.entity.ArticleShare;
import com.blog.service.ArticleShareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/article/share")
@Tag(name = "文章分享")
@RequiredArgsConstructor
public class ArticleShareController {

    private final ArticleShareService articleShareService;

    /**
     * 记录文章分享
     */
    @Operation(summary = "记录文章分享")
    @PostMapping("/add")
    public Result<Void> addShare(@RequestBody ArticleShare share) {
        articleShareService.addShare(share);
        return Result.success("文章分享成功",null);
    }

    /**
     * 取消分享（根据ID删除）
     */
    @Operation(summary = "取消分享")
    @PostMapping("/cancel/{id}")
    public Result<Void> cancelShare(@PathVariable Long id) {
        articleShareService.cancelShare(id);
        return Result.success("取消分享成功",null);
    }

    /**
     * 分页查询某文章的分享记录
     */
    @Operation(summary = "分页查询分享列表")
    @GetMapping("/page")
    public Result<?> getSharePage(
            @RequestParam Long articleId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(articleShareService.getSharePage(articleId, pageNum, pageSize));
    }

    /**
     * 查询文章分享总数
     */
    @Operation(summary = "获取文章分享数量")
    @GetMapping("/count/{articleId}")
    public Result<Long> getShareCount(@PathVariable Long articleId) {
        return Result.success(articleShareService.getShareCount(articleId));
    }
}