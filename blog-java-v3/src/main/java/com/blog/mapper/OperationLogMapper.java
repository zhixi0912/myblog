package com.blog.mapper;

import com.blog.commom.model.dto.OperationLogPageDTO;
import com.blog.entity.OperationLog;
import io.lettuce.core.dynamic.annotation.Param;

import java.util.List;

/**
* @author 38289
* @description 针对表【operation_log(操作日志表)】的数据库操作Mapper
* @createDate 2026-04-17 12:22:22
* @Entity com.blog.entity.OperationLog
*/
public interface OperationLogMapper {

    int deleteByPrimaryKey(Long id);

    int insert(OperationLog record);

    int insertSelective(OperationLog record);

    OperationLog selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(OperationLog record);

    int updateByPrimaryKey(OperationLog record);

    // 批量删除
    int batchDelete(@Param("ids") List<Long> ids);

    // 分页查询
    List<OperationLog> selectLogPage(
            @Param("dto") OperationLogPageDTO dto,
            @Param("start") Integer start,
            @Param("pageSize") Integer pageSize);

    // 查询总数
    Long selectLogTotal(@Param("dto") OperationLogPageDTO dto);

    // 导出全部（无分页）
    List<OperationLog> selectLogExport(@Param("dto") OperationLogPageDTO dto);

    // 新增操作日志（通用方法，供其他模块调用）
    int addOperationLog(
            @Param("userType") Integer userType,
            @Param("userId") Long userId,
            @Param("operType") String operType,
            @Param("operModule") String operModule,
            @Param("operContent") String operContent,
            @Param("operResult") Integer operResult,
            @Param("ip") String ip,
            @Param("userAgent") String userAgent);
}
