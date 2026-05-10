package com.blog.controller;

import com.blog.commom.result.Result;
import com.blog.entity.ArticleCollect;
import com.blog.service.ArticleCollectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/article/collect")
@RequiredArgsConstructor
@Tag(name = "文章收藏")
public class ArticleCollectController {

    private final ArticleCollectService articleCollectService;

    @Operation(summary = "收藏/取消收藏")
    @PostMapping("/toggle/{articleId}")
    public Result<Boolean> collect(@PathVariable Long articleId,
                                   @RequestParam Long userId) {
        boolean isCollect = articleCollectService.collectOrCancel(articleId, userId);
        return Result.success(isCollect);
    }

    @Operation(summary = "查询是否已收藏")
    @GetMapping("/isCollect/{articleId}")
    public Result<Boolean> isCollect(@PathVariable Long articleId,
                                     @RequestParam Long userId) {
        return Result.success(articleCollectService.isCollect(articleId, userId));
    }

    @Operation(summary = "查询文章收藏数")
    @GetMapping("/count/{articleId}")
    public Result<Long> count(@PathVariable Long articleId) {
        return Result.success(articleCollectService.getCollectCount(articleId));
    }

    @Operation(summary = "分页查询用户收藏列表")
    @GetMapping("/user/list")
    public Result<List<ArticleCollect>> userList(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(articleCollectService.getUserCollectList(userId, pageNum, pageSize));
    }

    @Operation(summary = "查询用户收藏总数")
    @GetMapping("/user/total")
    public Result<Long> userTotal(@RequestParam Long userId) {
        return Result.success(articleCollectService.getUserCollectTotal(userId));
    }
}