package com.blog.controller;

import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.ArticleSharePageDTO;
import com.blog.commom.result.Result;
import com.blog.entity.ArticleShare;
import com.blog.service.ArticleShareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/share")
@Tag(name = "文章分享", description = "分享、取消分享、分页查询、统计")
@Slf4j
@CrossOrigin
public class ArticleShareController {

    @Resource
    private ArticleShareService shareService;

    @PostMapping("/add")
    @Operation(summary = "新增分享", description = "用户分享文章时记录")
    public Result<?> addShare(@RequestBody ArticleShare share) {
        shareService.addShare(share);
        return Result.success("分享成功");
    }

    @PostMapping("/cancel")
    @Operation(summary = "取消分享", description = "根据分享ID取消")
    public Result<?> cancelShare(@RequestParam Long id) {
        shareService.cancelShare(id);
        return Result.success("取消分享成功");
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询分享记录")
    public Result<PageInfo<ArticleShare, ArticleSharePageDTO>> page(ArticleSharePageDTO dto) {
        return Result.success(shareService.pageShare(dto));
    }

    @GetMapping("/count/{articleId}")
    @Operation(summary = "查询文章分享总数")
    public Result<Long> count(@PathVariable Long articleId) {
        return Result.success(shareService.getShareCount(articleId));
    }
}
