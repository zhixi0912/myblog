package com.blog.service.impl;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.entity.ArticleShare;
import com.blog.mapper.ArticleShareMapper;
import com.blog.service.ArticleShareService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleShareServiceImpl implements ArticleShareService {

    private final ArticleShareMapper shareMapper;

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
        if (id == null) {
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        }
        shareMapper.deleteByPrimaryKey(id);
    }

    @Override
    public List<ArticleShare> getSharePage(Long articleId, Integer pageNum, Integer pageSize) {
        int start = (pageNum - 1) * pageSize;
        return shareMapper.selectSharePage(articleId, start, pageSize);
    }

    @Override
    public Long getShareCount(Long articleId) {
        return shareMapper.selectShareCountByArticleId(articleId);
    }
}