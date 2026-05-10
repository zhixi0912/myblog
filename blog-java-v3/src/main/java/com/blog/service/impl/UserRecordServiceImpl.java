package com.blog.service.impl;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.UserRecordPageDTO;
import com.blog.entity.UserRecord;
import com.blog.mapper.UserRecordMapper;
import com.blog.service.UserRecordService;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;



import java.io.IOException;
import java.net.URLEncoder;
import java.util.Date;
import java.util.List;

@Service
public class UserRecordServiceImpl implements UserRecordService {

    @Resource
    private UserRecordMapper recordMapper;

    @Override
    public PageInfo<UserRecord, UserRecordPageDTO> pageRecord(UserRecordPageDTO dto) {
        // 分页参数兜底
        int pageNum = dto.getPageNum() == null || dto.getPageNum() <= 0 ? 1 : dto.getPageNum();
        int pageSize = dto.getPageSize() == null || dto.getPageSize() <= 0 ? 10 : dto.getPageSize();
        int start = (pageNum - 1) * pageSize;

        // 查询数据
        List<UserRecord> list = recordMapper.selectRecordPage(dto, start, pageSize);
        Long total = recordMapper.selectRecordTotal(dto);

        // 补充临时字段（关联文章/用户表，此处占位，需对接实际表）
        list.forEach(record -> {
            record.setArticleTitle(record.getArticleId() == null ? "首页" : "文章" + record.getArticleId());
            record.setUserName(record.getUserId() == null ? "未登录游客" : "游客" + record.getUserId());
        });

        // 封装分页结果
        PageInfo<UserRecord, UserRecordPageDTO> pageInfo = new PageInfo<>(list, total, pageNum, pageSize);
        pageInfo.setParams(dto);
        return pageInfo;
    }

    @Override
    public void deleteRecord(Long id) {
        if (id == null) {
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        }
        // 校验记录存在
        if (recordMapper.selectByPrimaryKey(id) == null) {
            throw new BusinessException(ResultEnum.RESULT_DATA_NONE);
        }
        recordMapper.deleteByPrimaryKey(id);
    }

    @Override
    public void batchDeleteRecord(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        }
        recordMapper.batchDelete(ids);
    }

    @Override
    public void exportRecord(UserRecordPageDTO dto, HttpServletResponse response) {
        // 查询导出数据
        List<UserRecord> list = recordMapper.selectRecordExport(dto);
        if (CollectionUtils.isEmpty(list)) {
            throw new BusinessException("暂无导出数据");
        }

        // 生成Excel
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("访问记录");
        // 表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"记录ID", "文章ID", "游客ID", "访问IP", "设备信息", "访问时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            // 样式（可选）
            CellStyle style = workbook.createCellStyle();
            style.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            cell.setCellStyle(style);
        }

        // 填充数据
        for (int i = 0; i < list.size(); i++) {
            UserRecord record = list.get(i);
            Row row = sheet.createRow(i + 1); // 从第1行开始

            // 统一转为String，POI完全支持
            row.createCell(0).setCellValue(record.getId() == null ? "" : String.valueOf(record.getId()));
            row.createCell(1).setCellValue(record.getArticleId() == null ? "首页" : String.valueOf(record.getArticleId()));
//            row.createCell(2).setCellValue(record.getVisitorId() == null ? "" : String.valueOf(record.getVisitorId()));
            row.createCell(3).setCellValue(record.getIp() == null ? "" : record.getIp());
//            row.createCell(4).setCellValue(record.getDevice() == null ? "" : record.getDevice());
            // 时间类型直接转String，或者用Date类型
//            row.createCell(5).setCellValue(record.getVisitTime() == null ? "" : record.getVisitTime().toString());
        }

        // 响应导出
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        try {
            String fileName = URLEncoder.encode("访问记录_" + System.currentTimeMillis() + ".xlsx", "UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            workbook.write(response.getOutputStream());
            workbook.close();
        } catch (IOException e) {
            throw new BusinessException(ResultEnum.BUSINESS_ERROR, "导出失败：" + e.getMessage());
        }
    }

    @Override
    public Long countArticleVisit(Long articleId) {
        if (articleId == null) {
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        }
        return recordMapper.countVisitByArticleId(articleId);
    }

    @Override
    public Long countTotalVisit(Date startTime, Date endTime) {
        return recordMapper.countTotalVisit(startTime, endTime);
    }
}
