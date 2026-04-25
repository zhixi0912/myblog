package com.blog.service.impl;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.ArticleSharePageDTO;
import com.blog.entity.ArticleShare;
import com.blog.mapper.ArticleShareMapper;
import com.blog.service.ArticleShareService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ArticleShareServiceImpl implements ArticleShareService {

    @Resource
    private ArticleShareMapper shareMapper;

    @Override
    public void addShare(ArticleShare share) {
        if (share.getArticleId() == null || share.getUserId() == null) {
            throw new BusinessException(ResultEnum.PARAM_NOT_COMPLETE);
        }
        share.setCreateTime(new Date());
        shareMapper.insertSelective(share);
    }

    @Override
    public void cancelShare(Long id) {
        if (id == null) throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        if (shareMapper.selectByPrimaryKey(id) == null) {
            throw new BusinessException(ResultEnum.RESULT_DATA_NONE);
        }
        shareMapper.deleteByPrimaryKey(id);
    }

    @Override
    public PageInfo<ArticleShare, ArticleSharePageDTO> pageShare(ArticleSharePageDTO dto) {
        int pageNum = dto.getPageNum() < 1 ? 1 : dto.getPageNum();
        int pageSize = dto.getPageSize() < 1 ? 10 : dto.getPageSize();
        int start = (pageNum - 1) * pageSize;

        List<ArticleShare> list = shareMapper.selectSharePage(dto, start, pageSize);
        Long total = shareMapper.selectShareTotal(dto);

        PageInfo<ArticleShare, ArticleSharePageDTO> pageInfo = new PageInfo<>(list, total, pageNum, pageSize);
        pageInfo.setParams(dto);
        return pageInfo;
    }

    @Override
    public Long getShareCount(Long articleId) {
        if (articleId == null) throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        return shareMapper.selectShareCountByArticleId(articleId);
    }
}