package com.blog.service.impl;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.MessageBoardDTO;
import com.blog.commom.model.dto.MessageBoardPageDTO;
import com.blog.entity.MessageBoard;
import com.blog.mapper.MessageBoardMapper;
import com.blog.service.MessageBoardService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class MessageBoardServiceImpl implements MessageBoardService {

    @Resource
    private MessageBoardMapper messageMapper;

    @Override
    public void addMessage(MessageBoardDTO dto) {
        // 参数校验
        if (dto.getUserId() == null || !StringUtils.hasText(dto.getContent())) {
            throw new BusinessException(ResultEnum.PARAM_NOT_COMPLETE);
        }

        // 封装实体
        MessageBoard message = new MessageBoard();
        BeanUtils.copyProperties(dto, message);
        message.setStatus(0); // 默认待审核
        message.setCreateTime(new Date());
        message.setUpdateTime(new Date());

        // 保存
        messageMapper.insertSelective(message);
    }

    @Override
    public PageInfo<MessageBoard, MessageBoardPageDTO> pageMessage(MessageBoardPageDTO dto) {
        // 分页参数兜底
        int pageNum = dto.getPageNum() == null || dto.getPageNum() <= 0 ? 1 : dto.getPageNum();
        int pageSize = dto.getPageSize() == null || dto.getPageSize() <= 0 ? 10 : dto.getPageSize();
        int start = (pageNum - 1) * pageSize;

        // 查询数据
        List<MessageBoard> list = messageMapper.selectMessagePage(dto, start, pageSize);
        Long total = messageMapper.selectMessageTotal(dto);

        // 补充状态名称
//        list.forEach(message -> {
//            message.setStatusName(message.getStatus() == 1 ? "已通过" : "待审核");
//            message.setUserName("游客" + message.getUserId());
//        });

        // 封装分页结果
        PageInfo<MessageBoard, MessageBoardPageDTO> pageInfo = new PageInfo<>(list, total, pageNum, pageSize);
        pageInfo.setParams(dto);
        return pageInfo;
    }

    @Override
    public void auditMessage(Long id, Integer status) {
        // 校验参数
        if (id == null || status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        }

        // 校验留言存在
        MessageBoard message = messageMapper.selectByPrimaryKey(id);
        if (message == null) {
            throw new BusinessException(ResultEnum.RESULT_DATA_NONE);
        }

        // 更新审核状态
        MessageBoard update = new MessageBoard();
        update.setId(id);
        update.setStatus(status);
        update.setUpdateTime(new Date());
        messageMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    public void batchAuditMessage(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty() || status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        }
        messageMapper.batchAuditMessage(ids, status);
    }

    @Override
    public void deleteMessage(Long id) {
        if (id == null) {
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        }
        if (messageMapper.selectByPrimaryKey(id) == null) {
            throw new BusinessException(ResultEnum.RESULT_DATA_NONE);
        }
        messageMapper.deleteByPrimaryKey(id);
    }
}
