package com.blog.mapper;

import com.blog.commom.model.dto.UserRecordPageDTO;
import com.blog.entity.UserRecord;
import io.lettuce.core.dynamic.annotation.Param;

import java.util.Date;
import java.util.List;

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

    // 批量删除
    int batchDelete(@Param("ids") List<Long> ids);

    // 分页查询
    List<UserRecord> selectRecordPage(
            @Param("dto") UserRecordPageDTO dto,
            @Param("start") Integer start,
            @Param("pageSize") Integer pageSize);

    // 查询总数
    Long selectRecordTotal(@Param("dto") UserRecordPageDTO dto);

    // 导出全部（无分页）
    List<UserRecord> selectRecordExport(@Param("dto") UserRecordPageDTO dto);

    // 统计访问量（按时间/文章）
    Long countVisitByArticleId(@Param("articleId") Long articleId);
    Long countTotalVisit(@Param("startTime") Date startTime, @Param("endTime") Date endTime);

}
