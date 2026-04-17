package com.blog.controller;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.ArticleDTO;
import com.blog.commom.model.dto.ArticlePageQueryDTO;
import com.blog.commom.model.vo.ArticleVO;
import com.blog.commom.result.Result;
import com.blog.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文章模块Controller
 * @author blogpro
 */
@RestController
@RequestMapping("/article")
@Tag(name = "文章管理", description = "文章增删改查、发布、置顶、点赞等接口")
@CrossOrigin
@Slf4j
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    /**
     * 新增文章
     */
    @PostMapping("/add")
    @Operation(summary = "新增文章", description = "新增文章（支持草稿/已发布状态）")
    public Result<?> addArticle(@Valid @RequestBody ArticleDTO dto) {
        try {
            articleService.addArticle(dto);
            return Result.success("新增文章成功");
        } catch (BusinessException e) {
            log.error("新增文章异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("新增文章系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    /**
     * 编辑文章
     */
    @PostMapping("/edit")
    @Operation(summary = "编辑文章", description = "编辑已有文章（支持状态修改）")
    public Result<?> editArticle(@Valid @RequestBody ArticleDTO dto) {
        try {
            if (dto.getId() == null) {
                throw new BusinessException(ResultEnum.PARAM_NOT_COMPLETE);
            }
            articleService.editArticle(dto);
            return Result.success("编辑文章成功");
        } catch (BusinessException e) {
            log.error("编辑文章异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("编辑文章系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    /**
     * 删除文章
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除文章", description = "物理删除文章")
    public Result<?> deleteArticle(
            @Parameter(description = "文章ID", required = true)
            @PathVariable Long id) {
        try {
            if (id == null || id <= 0) {
                throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
            }
            articleService.deleteArticle(id);
            return Result.success("删除文章成功");
        } catch (BusinessException e) {
            log.error("删除文章异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("删除文章系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    /**
     * 分页查询文章列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询文章列表", description = "支持标题、分类、状态、置顶、作者筛选")
    public Result<PageInfo<ArticleVO, ArticlePageQueryDTO>> pageArticle(ArticlePageQueryDTO dto) {
        try {
            // 参数兜底
            if (dto == null) {
                dto = new ArticlePageQueryDTO();
            }
            if (dto.getPageNum() == null || dto.getPageNum() <= 0) {
                dto.setPageNum(1);
            }
            if (dto.getPageSize() == null || dto.getPageSize() <= 0 || dto.getPageSize() > 100) {
                dto.setPageSize(10);
            }

            PageInfo<ArticleVO, ArticlePageQueryDTO> pageInfo = articleService.pageArticle(dto);
            return Result.success(pageInfo);
        } catch (BusinessException e) {
            log.error("分页查询文章异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("分页查询文章系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    /**
     * 查询文章详情
     */
    @GetMapping("/detail/{id}")
    @Operation(summary = "查询文章详情", description = "查询文章完整信息，自动增加阅读量")
    public Result<ArticleVO> getArticleById(
            @Parameter(description = "文章ID", required = true)
            @PathVariable Long id) {
        try {
            if (id == null || id <= 0) {
                throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
            }
            ArticleVO vo = articleService.getArticleById(id);
            return Result.success(vo);
        } catch (BusinessException e) {
            log.error("查询文章详情异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("查询文章详情系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    /**
     * 置顶/取消置顶文章
     */
    @PostMapping("/top/{id}")
    @Operation(summary = "置顶/取消置顶文章", description = "isTop=1置顶，isTop=0取消置顶")
    public Result<?> updateArticleTop(
            @Parameter(description = "文章ID", required = true) @PathVariable Long id,
            @Parameter(description = "是否置顶 0-否 1-是", required = true) @RequestParam Integer isTop) {
        try {
            articleService.updateArticleTop(id, isTop);
            String message = isTop == 1 ? "置顶文章成功" : "取消置顶成功";
            return Result.success(message);
        } catch (BusinessException e) {
            log.error("修改置顶状态异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("修改置顶状态系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    /**
     * 点赞文章
     */
    @PostMapping("/like/{id}")
    @Operation(summary = "点赞文章", description = "文章点赞数+1")
    public Result<?> likeArticle(
            @Parameter(description = "文章ID", required = true) @PathVariable Long id) {
        try {
            articleService.likeArticle(id);
            return Result.success("点赞成功");
        } catch (BusinessException e) {
            log.error("点赞文章异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("点赞文章系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    /**
     * 收藏文章
     */
    @PostMapping("/collect/{id}")
    @Operation(summary = "收藏文章", description = "文章收藏数+1")
    public Result<?> collectArticle(
            @Parameter(description = "文章ID", required = true) @PathVariable Long id) {
        try {
            articleService.collectArticle(id);
            return Result.success("收藏成功");
        } catch (BusinessException e) {
            log.error("收藏文章异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("收藏文章系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    /**
     * 查询已发布的文章列表（前台展示）
     */
    @GetMapping("/published/list")
    @Operation(summary = "查询已发布文章列表", description = "前台展示用，不分页")
    public Result<List<ArticleVO>> listPublishedArticle() {
        try {
            List<ArticleVO> list = articleService.listPublishedArticle();
            return Result.success(list);
        } catch (BusinessException e) {
            log.error("查询已发布文章异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("查询已发布文章系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }
}
