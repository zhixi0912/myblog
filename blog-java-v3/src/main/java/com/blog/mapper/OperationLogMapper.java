package com.blog.mapper;

import com.blog.entity.OperationLog;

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

}
