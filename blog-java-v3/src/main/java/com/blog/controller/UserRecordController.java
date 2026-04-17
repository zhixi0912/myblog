package com.blog.controller;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.BatchDeleteDTO;
import com.blog.commom.model.dto.UserRecordPageDTO;
import com.blog.commom.result.Result;
import com.blog.entity.UserRecord;
import com.blog.service.UserRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@RestController
@RequestMapping("/admin/record")
@Tag(name = "访问记录管理", description = "所有管理员可操作的访问记录管理接口")
@Slf4j
@CrossOrigin
public class UserRecordController {

    @Resource
    private UserRecordService recordService;

    @GetMapping("/page")
    @Operation(summary = "分页查询访问记录", description = "所有管理员可查询，支持多条件筛选")
    public Result<PageInfo<UserRecord, UserRecordPageDTO>> pageRecord(UserRecordPageDTO dto) {
        try {
            PageInfo<UserRecord, UserRecordPageDTO> pageInfo = recordService.pageRecord(dto);
            return Result.success(pageInfo);
        } catch (BusinessException e) {
            log.error("分页查询访问记录异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("分页查询访问记录系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除单条访问记录", description = "所有管理员可操作")
    public Result<?> deleteRecord(@PathVariable Long id) {
        try {
            recordService.deleteRecord(id);
            return Result.success("访问记录删除成功");
        } catch (BusinessException e) {
            log.error("删除访问记录异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("删除访问记录系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @PostMapping("/batch-delete")
    @Operation(summary = "批量删除访问记录", description = "所有管理员可操作")
    public Result<?> batchDeleteRecord(@Valid @RequestBody BatchDeleteDTO dto) {
        try {
            recordService.batchDeleteRecord(dto.getIds());
            return Result.success("访问记录批量删除成功");
        } catch (BusinessException e) {
            log.error("批量删除访问记录异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("批量删除访问记录系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @PostMapping("/export")
    @Operation(summary = "导出访问记录", description = "所有管理员可操作，按筛选条件导出Excel")
    public void exportRecord(@RequestBody UserRecordPageDTO dto, HttpServletResponse response) {
        try {
            // 1. 先设置好Excel导出的响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            String fileName = URLEncoder.encode("访问记录_" + System.currentTimeMillis() + ".xlsx", StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

            // 2. 执行导出逻辑（内部会调用getOutputStream()）
            recordService.exportRecord(dto, response);

        } catch (BusinessException e) {
            log.error("导出访问记录异常：{}", e.getMessage(), e);
            // 关键：重置响应，清除之前的Excel头和流状态
            response.reset();

            // 设置为JSON响应
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            // 单独捕获getWriter()的IOException
            try {
                response.getWriter().write(Result.error(e.getCode(), e.getMessage()).toString());
            } catch (IOException ioEx) {
                log.error("写异常响应失败：{}", ioEx.getMessage(), ioEx);
            }

        } catch (Exception e) {
            log.error("导出访问记录系统异常", e);
            response.reset();

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            try {
                response.getWriter().write(Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage()).toString());
            } catch (IOException ioEx) {
                log.error("写异常响应失败：{}", ioEx.getMessage(), ioEx);
            }
        }
    }

    @GetMapping("/count/article/{articleId}")
    @Operation(summary = "统计文章访问量", description = "所有管理员可查询")
    public Result<Long> countArticleVisit(@PathVariable Long articleId) {
        try {
            Long count = recordService.countArticleVisit(articleId);
            return Result.success(count);
        } catch (BusinessException e) {
            log.error("统计文章访问量异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("统计文章访问量系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @GetMapping("/count/total")
    @Operation(summary = "统计总访问量", description = "所有管理员可查询，支持时间范围筛选")
    public Result<Long> countTotalVisit(@RequestParam(required = false) Date startTime,
                                        @RequestParam(required = false) Date endTime) {
        try {
            Long count = recordService.countTotalVisit(startTime, endTime);
            return Result.success(count);
        } catch (BusinessException e) {
            log.error("统计总访问量异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("统计总访问量系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }
}
