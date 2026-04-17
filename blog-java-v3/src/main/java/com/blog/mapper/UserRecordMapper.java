package com.blog.mapper;

import com.blog.entity.UserRecord;

/**
* @author 38289
* @description 针对表【user_record(访问记录表)】的数据库操作Mapper
* @createDate 2026-04-17 12:22:05
* @Entity com.blog.entity.UserRecord
*/
public interface UserRecordMapper {

    int deleteByPrimaryKey(Long id);

    int insert(UserRecord record);

    int insertSelective(UserRecord record);

    UserRecord selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(UserRecord record);

    int updateByPrimaryKey(UserRecord record);

}
