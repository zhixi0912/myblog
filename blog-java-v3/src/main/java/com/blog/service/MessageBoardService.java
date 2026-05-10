package com.blog.service;

import com.blog.entity.MessageBoard;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.MessageBoardDTO;
import com.blog.commom.model.dto.MessageBoardPageDTO;

import java.util.List;

public interface MessageBoardService {
    /** 新增留言 */
    void addMessage(MessageBoardDTO dto);

    /** 分页查询留言 */
    PageInfo<MessageBoard, MessageBoardPageDTO> pageMessage(MessageBoardPageDTO dto);

    /** 审核留言 */
    void auditMessage(Long id, Integer status);

    /** 批量审核留言 */
    void batchAuditMessage(List<Long> ids, Integer status);

    /** 删除留言 */
    void deleteMessage(Long id);
}
