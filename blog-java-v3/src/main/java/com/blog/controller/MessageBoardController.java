package com.blog.controller;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.MessageBoardDTO;
import com.blog.commom.model.dto.MessageBoardPageDTO;
import com.blog.commom.result.Result;
import com.blog.entity.MessageBoard;
import com.blog.service.MessageBoardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("/message")
@Tag(name = "留言管理", description = "留言板增删改查、审核接口")
@Slf4j
@CrossOrigin
public class MessageBoardController {

    @Resource
    private MessageBoardService messageService;

    @PostMapping("/add")
    @Operation(summary = "新增留言", description = "用户发布留言/回复")
    public Result<?> addMessage(@Valid @RequestBody MessageBoardDTO dto) {
        try {
            messageService.addMessage(dto);
            return Result.success("留言发布成功，等待审核");
        } catch (BusinessException e) {
            log.error("新增留言异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("新增留言系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询留言", description = "按用户ID、状态筛选留言")
    public Result<PageInfo<MessageBoard, MessageBoardPageDTO>> pageMessage(MessageBoardPageDTO dto) {
        try {
            PageInfo<MessageBoard, MessageBoardPageDTO> pageInfo = messageService.pageMessage(dto);
            return Result.success(pageInfo);
        } catch (BusinessException e) {
            log.error("分页查询留言异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("分页查询留言系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @PostMapping("/audit/{id}")
    @Operation(summary = "审核留言", description = "审核单条留言（1-通过 0-待审核）")
    public Result<?> auditMessage(@PathVariable Long id, @RequestParam Integer status) {
        try {
            messageService.auditMessage(id, status);
            String msg = status == 1 ? "留言审核通过" : "留言恢复待审核";
            return Result.success(msg);
        } catch (BusinessException e) {
            log.error("审核留言异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("审核留言系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @PostMapping("/batch-audit")
    @Operation(summary = "批量审核留言", description = "批量审核留言（1-通过 0-待审核）")
    public Result<?> batchAuditMessage(@RequestParam List<Long> ids, @RequestParam Integer status) {
        try {
            messageService.batchAuditMessage(ids, status);
            String msg = status == 1 ? "留言批量审核通过" : "留言批量恢复待审核";
            return Result.success(msg);
        } catch (BusinessException e) {
            log.error("批量审核留言异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("批量审核留言系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除留言", description = "删除单条留言")
    public Result<?> deleteMessage(@PathVariable Long id) {
        try {
            messageService.deleteMessage(id);
            return Result.success("留言删除成功");
        } catch (BusinessException e) {
            log.error("删除留言异常：{}", e.getMessage(), e);
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("删除留言系统异常", e);
            return Result.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage());
        }
    }
}
