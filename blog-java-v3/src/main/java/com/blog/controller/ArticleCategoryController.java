package com.blog.controller;

import cn.hutool.core.util.StrUtil;
import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.ArticleCategoryDTO;
import com.blog.commom.model.dto.PageQueryDTO;
import com.blog.commom.model.vo.ArticleCategoryVO;
import com.blog.commom.result.Result;
import com.blog.service.ArticleCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/article/category")
@Tag(name = "文章分类管理", description = "文章分类增删改查接口")
@CrossOrigin
@Slf4j
public class ArticleCategoryController {

    @Autowired
    private ArticleCategoryService articleCategoryService;

    /**
     * 新增文章分类
     */
    @PostMapping("/add")
    @Operation(summary = "新增文章分类", description = "新增文章分类（需校验名称唯一性）")
    public Result<?> addCategory(@Valid @RequestBody ArticleCategoryDTO dto, HttpServletRequest request) {
        try {
            // 前置参数兜底校验（补充JSR380未覆盖的场景）
            if (dto == null) {
                throw new BusinessException(ResultEnum.PARAM_IS_BLANK);
            }
            articleCategoryService.addCategory(dto, request);
            return Result.success("新增分类成功");
        } catch (BusinessException e) {
            log.error("新增分类业务异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("新增分类系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    /**
     * 编辑文章分类
     */
    @PostMapping("/edit")
    @Operation(summary = "编辑文章分类", description = "编辑已有分类（需校验名称唯一性）")
    public Result<?> editCategory(@Valid @RequestBody ArticleCategoryDTO dto) {
        try {
            // 校验编辑必备参数
            if (dto == null || dto.getId() == null) {
                throw new BusinessException(ResultEnum.PARAM_NOT_COMPLETE);
            }
            articleCategoryService.editCategory(dto);
            return Result.success("编辑分类成功");
        } catch (BusinessException e) {
            log.error("编辑分类业务异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("编辑分类系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    /**
     * 删除文章分类
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除文章分类", description = "删除分类（支持批量，有子分类/文章禁止删除）")
    public Result<?> deleteCategory(@RequestBody String attrGroupIds) {
        try {
            // 校验参数非空
            if (StrUtil.isBlank(attrGroupIds)) {
                throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
            }

            articleCategoryService.deleteCategory(attrGroupIds);
            return Result.success("删除分类成功");
        } catch (BusinessException e) {
            log.error("删除分类业务异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("删除分类系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    /**
     * 分页查询分类列表
     * 核心调整：返回自定义PageInfo，替代MyBatis-Plus的IPage
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询分类列表", description = "支持名称模糊查询、状态筛选")
    public Result<PageInfo<ArticleCategoryVO, ?>> pageCategory(PageQueryDTO dto) {
        try {
            // 分页参数默认值兜底
            if (dto == null) {
                dto = new PageQueryDTO();
            }
            if (dto.getPageNum() == null || dto.getPageNum() <= 0) {
                dto.setPageNum(1);
            }
            if (dto.getPageSize() == null || dto.getPageSize() <= 0 || dto.getPageSize() > 100) {
                dto.setPageSize(10); // 限制最大页大小
            }
            // 调用Service获取自定义分页对象
            PageInfo<ArticleCategoryVO, ?> pageInfo = articleCategoryService.pageCategory(dto);
            return Result.success(pageInfo);
        } catch (BusinessException e) {
            log.error("分页查询分类业务异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("分页查询分类系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    /**
     * 查询所有启用的分类（不分页）
     */
    @GetMapping("/list")
    @Operation(summary = "查询所有启用的分类", description = "用于前端下拉选择等场景")
    public Result<List<ArticleCategoryVO>> listAllCategory() {
        try {
            List<ArticleCategoryVO> list = articleCategoryService.listAllCategory();
            return Result.success(list);
        } catch (BusinessException e) {
            log.error("查询分类列表业务异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("查询分类列表系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    /**
     * 根据ID查询分类详情
     */
    @GetMapping("/detail/{id}")
    @Operation(summary = "查询分类详情", description = "根据ID查询分类完整信息")
    public Result<ArticleCategoryVO> getCategoryById(
            @Parameter(description = "分类ID", required = true)
            @PathVariable Long id) {
        try {
            // 校验查询ID非空
            if (id == null || id <= 0) {
                throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
            }
            ArticleCategoryVO vo = articleCategoryService.getCategoryById(id);
            return Result.success(vo);
        } catch (BusinessException e) {
            log.error("查询分类详情业务异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("查询分类详情系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }
}
