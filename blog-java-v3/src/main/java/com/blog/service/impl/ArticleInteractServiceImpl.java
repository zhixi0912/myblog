package com.blog.service.impl;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.ArticleInteractDTO;
import com.blog.commom.model.dto.ArticleShareDTO;
import com.blog.entity.ArticleCollect;
import com.blog.entity.ArticleLike;
import com.blog.entity.ArticleShare;
import com.blog.mapper.ArticleCollectMapper;
import com.blog.mapper.ArticleLikeMapper;
import com.blog.mapper.ArticleShareMapper;
import com.blog.service.ArticleInteractService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class ArticleInteractServiceImpl implements ArticleInteractService {

    @Resource
    private ArticleLikeMapper likeMapper;
    @Resource
    private ArticleCollectMapper collectMapper;
    @Resource
    private ArticleShareMapper shareMapper;

    @Override
    public void likeArticle(ArticleInteractDTO dto) {
        // 参数校验
        if (dto.getArticleId() == null || dto.getUserId() == null) {
            throw new BusinessException(ResultEnum.PARAM_NOT_COMPLETE);
        }

        // 查询是否已点赞
        ArticleLike exist = likeMapper.selectByArticleAndUser(dto.getArticleId(), dto.getUserId());
        if (exist != null) {
            // 取消点赞
            likeMapper.deleteByArticleAndUser(dto.getArticleId(), dto.getUserId());
        } else {
            // 新增点赞
            ArticleLike like = new ArticleLike();
            like.setArticleId(dto.getArticleId());
            like.setUserId(dto.getUserId());
            like.setCreateTime(new Date());
            likeMapper.insertSelective(like);
        }
    }

    @Override
    public void collectArticle(ArticleInteractDTO dto) {
        // 参数校验
        if (dto.getArticleId() == null || dto.getUserId() == null) {
            throw new BusinessException(ResultEnum.PARAM_NOT_COMPLETE);
        }

        // 查询是否已收藏
        ArticleCollect exist = collectMapper.selectByArticleAndUser(dto.getArticleId(), dto.getUserId());
        if (exist != null) {
            // 取消收藏
            collectMapper.deleteByArticleAndUser(dto.getArticleId(), dto.getUserId());
        } else {
            // 新增收藏
            ArticleCollect collect = new ArticleCollect();
            collect.setArticleId(dto.getArticleId());
            collect.setUserId(dto.getUserId());
            collect.setCreateTime(new Date());
            collectMapper.insertSelective(collect);
        }
    }

    @Override
    public void shareArticle(ArticleShareDTO dto) {
        // 参数校验
        if (dto.getArticleId() == null || dto.getUserId() == null || dto.getPlatform() == null) {
            throw new BusinessException(ResultEnum.PARAM_NOT_COMPLETE);
        }

        // 新增分享记录
        ArticleShare share = new ArticleShare();
        share.setArticleId(dto.getArticleId());
        share.setUserId(dto.getUserId());
        share.setPlatform(dto.getPlatform());
        share.setCreateTime(new Date());
        shareMapper.insertSelective(share);
    }

    @Override
    public PageInfo<ArticleCollect, ArticleInteractDTO> getUserCollectList(Long userId, Integer pageNum, Integer pageSize) {
        // 参数兜底
        pageNum = pageNum == null || pageNum <= 0 ? 1 : pageNum;
        pageSize = pageSize == null || pageSize <= 0 ? 10 : pageSize;
        int start = (pageNum - 1) * pageSize;

        // 查询数据
        List<ArticleCollect> list = collectMapper.selectCollectByUserId(userId, start, pageSize);
        Long total = collectMapper.selectCollectTotalByUserId(userId);

        // 封装分页结果
        PageInfo<ArticleCollect, ArticleInteractDTO> pageInfo = new PageInfo<>(list, total, pageNum, pageSize);
        return pageInfo;
    }

    @Override
    public Long getLikeCount(Long articleId) {
        if (articleId == null) {
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        }
        return likeMapper.selectLikeCountByArticleId(articleId);
    }

    @Override
    public Long getCollectCount(Long articleId) {
        if (articleId == null) {
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        }
        return collectMapper.selectCollectCountByArticleId(articleId);
    }

    @Override
    public Long getShareCount(Long articleId) {
        if (articleId == null) {
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        }
        return shareMapper.selectShareCountByArticleId(articleId);
    }
}