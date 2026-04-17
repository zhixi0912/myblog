package com.blog.mapper;

import com.blog.commom.model.dto.MessageBoardPageDTO;
import com.blog.entity.MessageBoard;
import io.lettuce.core.dynamic.annotation.Param;

import java.util.List;

/**
* @author 38289
* @description 针对表【message_board(留言板表)】的数据库操作Mapper
* @createDate 2026-04-17 11:26:11
* @Entity com.blog.entity.MessageBoard
*/
public interface MessageBoardMapper {

    int deleteByPrimaryKey(Long id);

    int insert(MessageBoard record);

    int insertSelective(MessageBoard record);

    MessageBoard selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(MessageBoard record);

    int updateByPrimaryKey(MessageBoard record);

    // 分页查询
    List<MessageBoard> selectMessagePage(
            @Param("dto") MessageBoardPageDTO dto,
            @Param("start") Integer start,
            @Param("pageSize") Integer pageSize);

    // 查询总数
    Long selectMessageTotal(@Param("dto") MessageBoardPageDTO dto);

    // 批量审核
    int batchAuditMessage(@Param("ids") List<Long> ids, @Param("status") Integer status);

}
