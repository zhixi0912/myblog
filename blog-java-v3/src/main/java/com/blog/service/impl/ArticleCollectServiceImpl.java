package com.blog.service.impl;

import com.blog.entity.ArticleCollect;
import com.blog.mapper.ArticleCollectMapper;
import com.blog.service.ArticleCollectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleCollectServiceImpl implements ArticleCollectService {

    private final ArticleCollectMapper articleCollectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean collectOrCancel(Long articleId, Long userId) {
        // 查询是否已收藏
        ArticleCollect collect = articleCollectMapper.selectByArticleAndUser(articleId, userId);
        if (collect != null) {
            // 已收藏 → 取消收藏
            articleCollectMapper.deleteByArticleAndUser(articleId, userId);
            return false;
        } else {
            // 未收藏 → 添加收藏
            ArticleCollect insert = new ArticleCollect();
            insert.setArticleId(articleId);
            insert.setUserId(userId);
            insert.setCreateTime(new Date());
            articleCollectMapper.insert(insert);
            return true;
        }
    }

    @Override
    public boolean isCollect(Long articleId, Long userId) {
        return articleCollectMapper.selectByArticleAndUser(articleId, userId) != null;
    }

    @Override
    public Long getCollectCount(Long articleId) {
        return articleCollectMapper.selectCollectCountByArticleId(articleId);
    }

    @Override
    public List<ArticleCollect> getUserCollectList(Long userId, Integer pageNum, Integer pageSize) {
        int start = (pageNum - 1) * pageSize;
        return articleCollectMapper.selectCollectByUserId(userId, start, pageSize);
    }

    @Override
    public Long getUserCollectTotal(Long userId) {
        return articleCollectMapper.selectCollectTotalByUserId(userId);
    }
}