package com.blog.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blog.commom.model.dto.LikeQueryDTO;
import com.blog.commom.result.Result;
import com.blog.entity.ArticleLike;
import com.blog.service.ArticleLikeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/article/like")
@RequiredArgsConstructor
@Tag(name = "文章点赞")
public class ArticleLikeController {

    private final ArticleLikeService articleLikeService;

    @Operation(summary = "点赞/取消点赞")
    @PostMapping("/toggle/{articleId}")
    public Result<Boolean> like(@PathVariable Long articleId,
                                @RequestParam Long userId) {
        boolean isLike = articleLikeService.likeOrUnlike(articleId, userId);
        return Result.success(isLike);
    }

    @Operation(summary = "分页查询点赞列表")
    @GetMapping("/page")
    public Result<IPage<ArticleLike>> page(LikeQueryDTO queryDTO) {
        return Result.success(articleLikeService.getLikePage(queryDTO));
    }

    @Operation(summary = "查询文章点赞数")
    @GetMapping("/count/{articleId}")
    public Result<Long> count(@PathVariable Long articleId) {
        return Result.success(articleLikeService.getLikeCount(articleId));
    }

    @Operation(summary = "查询是否点赞")
    @GetMapping("/isLike/{articleId}")
    public Result<Boolean> isLike(@PathVariable Long articleId,
                                  @RequestParam Long userId) {
        return Result.success(articleLikeService.isLike(articleId, userId));
    }
}
