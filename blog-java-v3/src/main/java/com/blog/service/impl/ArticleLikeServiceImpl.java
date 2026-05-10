package com.blog.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.commom.model.dto.LikeQueryDTO;
import com.blog.entity.ArticleLike;
import com.blog.mapper.ArticleLikeMapper;
import com.blog.service.ArticleLikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class ArticleLikeServiceImpl implements ArticleLikeService {

    private final ArticleLikeMapper articleLikeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean likeOrUnlike(Long articleId, Long userId) {
        ArticleLike like = articleLikeMapper.selectByArticleAndUser(articleId, userId);
        if (like != null) {
            articleLikeMapper.deleteByArticleAndUser(articleId, userId);
            return false;
        } else {
            ArticleLike insert = new ArticleLike();
            insert.setArticleId(articleId);
            insert.setUserId(userId);
            insert.setCreateTime(new Date());
            articleLikeMapper.insert(insert);
            return true;
        }
    }

    @Override
    public IPage<ArticleLike> getLikePage(LikeQueryDTO queryDTO) {
        Page<ArticleLike> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        return articleLikeMapper.selectPage(page, queryDTO.getArticleId());
    }

    @Override
    public Long getLikeCount(Long articleId) {
        return articleLikeMapper.selectLikeCountByArticleId(articleId);
    }
}