package com.blog.service;

import com.blog.entity.OperationLog;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.OperationLogPageDTO;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

public interface OperationLogService {
    /** 分页查询操作日志（仅超级管理员） */
    PageInfo<OperationLog, OperationLogPageDTO> pageLog(Long adminId, OperationLogPageDTO dto);

    /** 单条删除操作日志（仅超级管理员） */
    void deleteLog(Long adminId, Long id);

    /** 批量删除操作日志（仅超级管理员） */
    void batchDeleteLog(Long adminId, List<Long> ids);

    /** 导出操作日志（仅超级管理员） */
    void exportLog(Long adminId, OperationLogPageDTO dto, HttpServletResponse response);

    /** 新增操作日志（通用方法，供其他模块调用） */
    void addOperationLog(Integer userType, Long userId, String operType, String operModule,
                         String operContent, Integer operResult, String ip, String userAgent);
}

