package com.blog.service;

import com.blog.entity.UserRecord;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.UserRecordPageDTO;
import jakarta.servlet.http.HttpServletResponse;


import java.util.Date;
import java.util.List;

public interface UserRecordService {
    /** 分页查询访问记录（所有管理员可看） */
    PageInfo<UserRecord, UserRecordPageDTO> pageRecord(UserRecordPageDTO dto);

    /** 单条删除访问记录 */
    void deleteRecord(Long id);

    /** 批量删除访问记录 */
    void batchDeleteRecord(List<Long> ids);

    /** 导出访问记录 */
    void exportRecord(UserRecordPageDTO dto, HttpServletResponse response);

    /** 统计文章访问量 */
    Long countArticleVisit(Long articleId);

    /** 统计总访问量 */
    Long countTotalVisit(Date startTime, Date endTime);
}
