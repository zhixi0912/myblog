package com.blog.controller;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.BatchDeleteDTO;
import com.blog.commom.model.dto.OperationLogPageDTO;
import com.blog.commom.result.Result;
import com.blog.entity.OperationLog;
import com.blog.service.OperationLogService;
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


@RestController
@RequestMapping("/admin/log")
@Tag(name = "操作日志管理", description = "仅超级管理员可操作的操作日志管理接口")
@Slf4j
@CrossOrigin
public class OperationLogController {

    @Resource
    private OperationLogService logService;

    @GetMapping("/page")
    @Operation(summary = "分页查询操作日志", description = "仅超级管理员可查询，支持多条件筛选")
    public Result<PageInfo<OperationLog, OperationLogPageDTO>> pageLog(
            @RequestParam Long adminId, // 当前登录管理员ID（需从Token解析，此处简化传参）
            OperationLogPageDTO dto) {
        try {
            PageInfo<OperationLog, OperationLogPageDTO> pageInfo = logService.pageLog(adminId, dto);
            return Result.success(pageInfo);
        } catch (BusinessException e) {
            log.error("分页查询操作日志异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("分页查询操作日志系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除单条操作日志", description = "仅超级管理员可操作")
    public Result<?> deleteLog(@RequestParam Long adminId, @PathVariable Long id) {
        try {
            logService.deleteLog(adminId, id);
            return Result.success("操作日志删除成功");
        } catch (BusinessException e) {
            log.error("删除操作日志异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("删除操作日志系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @PostMapping("/batch-delete")
    @Operation(summary = "批量删除操作日志", description = "仅超级管理员可操作")
    public Result<?> batchDeleteLog(@RequestParam Long adminId, @Valid @RequestBody BatchDeleteDTO dto) {
        try {
            logService.batchDeleteLog(adminId, dto.getIds());
            return Result.success("操作日志批量删除成功");
        } catch (BusinessException e) {
            log.error("批量删除操作日志异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("批量删除操作日志系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @PostMapping("/export")
    @Operation(summary = "导出操作日志", description = "仅超级管理员可操作，按筛选条件导出Excel")
    public void exportLog(
            @RequestParam Long adminId,
            @RequestBody OperationLogPageDTO dto,
            HttpServletResponse response) {

        try {
            // 1. 提前设置好Excel导出的响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            String fileName = URLEncoder.encode("操作日志_" + System.currentTimeMillis() + ".xlsx", StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

            // 2. 执行导出业务
            logService.exportLog(adminId, dto, response);

        } catch (BusinessException e) {
            log.error("导出操作日志异常：{}", e.getMessage(), e);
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
            log.error("导出操作日志系统异常", e);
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

    // 通用新增操作日志接口（供其他模块调用，如：文章发布、评论审核）
    @PostMapping("/add")
    @Operation(summary = "新增操作日志", description = "系统内部调用，记录操作行为")
    public Result<?> addOperationLog(
            @RequestParam Integer userType,
            @RequestParam Long userId,
            @RequestParam String operType,
            @RequestParam String operModule,
            @RequestParam String operContent,
            @RequestParam(defaultValue = "1") Integer operResult,
            @RequestParam String ip,
            @RequestParam String userAgent) {
        try {
            logService.addOperationLog(userType, userId, operType, operModule, operContent, operResult, ip, userAgent);
            return Result.success();
        } catch (Exception e) {
            log.error("新增操作日志异常", e);
            return Result.error("操作日志记录失败");
        }
    }
}
