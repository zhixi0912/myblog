package com.blog.mapper;

import com.blog.entity.MessageBoard;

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

}
