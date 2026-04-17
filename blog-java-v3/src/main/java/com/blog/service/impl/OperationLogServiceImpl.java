package com.blog.service.impl;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.OperationLogPageDTO;
import com.blog.entity.OperationLog;
import com.blog.mapper.AdministratorMapper;
import com.blog.mapper.OperationLogMapper;
import com.blog.service.OperationLogService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

@Service
@Slf4j
public class OperationLogServiceImpl implements OperationLogService {

    @Resource
    private OperationLogMapper logMapper;
    @Resource
    private AdministratorMapper adminMapper;

    // 权限校验：是否为超级管理员
    private void checkSuperAdmin(Long adminId) {
        if (adminId == null) {
            throw new BusinessException(ResultEnum.PERMISSION_UNAUTHENTICATED);
        }
        Integer count = adminMapper.checkSuperAdmin(adminId);
        if (count == null || count == 0) {
            throw new BusinessException(ResultEnum.PERMISSION_UNAUTHORIZED, "仅超级管理员可操作");
        }
    }

    @Override
    public PageInfo<OperationLog, OperationLogPageDTO> pageLog(Long adminId, OperationLogPageDTO dto) {
        // 校验超级管理员权限
        checkSuperAdmin(adminId);

        // 分页参数兜底
        int pageNum = dto.getPageNum() == null || dto.getPageNum() <= 0 ? 1 : dto.getPageNum();
        int pageSize = dto.getPageSize() == null || dto.getPageSize() <= 0 ? 10 : dto.getPageSize();
        int start = (pageNum - 1) * pageSize;

        // 查询数据
        List<OperationLog> list = logMapper.selectLogPage(dto, start, pageSize);
        Long total = logMapper.selectLogTotal(dto);

        // 补充临时字段
        list.forEach(log -> {
            // 用户类型名称
            log.setUserTypeName(log.getUserType() == 1 ? "管理员" : "游客");
            // 操作结果名称
            log.setOperResultName(log.getOperResult() == 1 ? "成功" : "失败");
            // 操作人名称（关联管理员/用户表，此处占位）
            log.setUserName(log.getUserType() == 1 ? "管理员" + log.getUserId() : "游客" + log.getUserId());
        });

        // 封装分页结果
        PageInfo<OperationLog, OperationLogPageDTO> pageInfo = new PageInfo<>(list, total, pageNum, pageSize);
        pageInfo.setParams(dto);
        return pageInfo;
    }

    @Override
    public void deleteLog(Long adminId, Long id) {
        // 校验权限
        checkSuperAdmin(adminId);
        if (id == null) {
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        }
        // 校验日志存在
        if (logMapper.selectByPrimaryKey(id) == null) {
            throw new BusinessException(ResultEnum.RESULT_DATA_NONE);
        }
        logMapper.deleteByPrimaryKey(id);
    }

    @Override
    public void batchDeleteLog(Long adminId, List<Long> ids) {
        // 校验权限
        checkSuperAdmin(adminId);
        if (CollectionUtils.isEmpty(ids)) {
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        }
        logMapper.batchDelete(ids);
    }

    @Override
    public void exportLog(Long adminId, OperationLogPageDTO dto, HttpServletResponse response) {
        // 校验权限
        checkSuperAdmin(adminId);

        // 查询导出数据
        List<OperationLog> list = logMapper.selectLogExport(dto);
        if (CollectionUtils.isEmpty(list)) {
            throw new BusinessException("暂无导出数据");
        }

        // 生成Excel
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("操作日志");
        // 表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"日志ID", "用户类型", "用户ID", "操作类型", "操作模块", "操作内容", "操作结果", "IP", "设备信息", "操作时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            // 样式
            CellStyle style = workbook.createCellStyle();
            style.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            cell.setCellStyle(style);
        }

        // 填充数据
        for (int i = 0; i < list.size(); i++) {
            OperationLog log = list.get(i);
            Row row = sheet.createRow(i + 1);

            // 所有字段统一转为String，彻底解决类型问题
            row.createCell(0).setCellValue(log.getId() == null ? "" : String.valueOf(log.getId()));
//            row.createCell(1).setCellValue(log.getOperationModule() == null ? "" : log.getOperationModule());
//            row.createCell(2).setCellValue(log.getOperationType() == null ? "" : log.getOperationType());
//            row.createCell(3).setCellValue(log.getRequestMethod() == null ? "" : log.getRequestMethod());
//            row.createCell(4).setCellValue(log.getRequestUrl() == null ? "" : log.getRequestUrl());
//            row.createCell(5).setCellValue(log.getRequestParams() == null ? "" : log.getRequestParams());
//            row.createCell(6).setCellValue(log.getResponseResult() == null ? "" : log.getResponseResult());
//            row.createCell(7).setCellValue(log.getIpAddress() == null ? "" : log.getIpAddress());
//            row.createCell(8).setCellValue(log.getOperator() == null ? "" : log.getOperator());
//            // 时间字段转String，也可以单独设置日期格式
//            row.createCell(9).setCellValue(log.getOperationTime() == null ? "" : log.getOperationTime().toString());
        }

        // 响应导出
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        try {
            String fileName = URLEncoder.encode("操作日志_" + System.currentTimeMillis() + ".xlsx", "UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            workbook.write(response.getOutputStream());
            workbook.close();
        } catch (IOException e) {
            throw new BusinessException(ResultEnum.BUSINESS_ERROR, "导出失败：" + e.getMessage());
        }
    }

    @Override
    public void addOperationLog(Integer userType, Long userId, String operType, String operModule,
                                String operContent, Integer operResult, String ip, String userAgent) {
        // 参数兜底
        operResult = operResult == null ? 1 : operResult;
        logMapper.addOperationLog(userType, userId, operType, operModule, operContent, operResult, ip, userAgent);
    }
}
