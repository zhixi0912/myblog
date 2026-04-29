package com.blog.service;

import com.blog.entity.ArticleCollect;
import java.util.List;

public interface ArticleCollectService {

    /**
     * 收藏 / 取消收藏
     */
    boolean collectOrCancel(Long articleId, Long userId);

    /**
     * 查询用户是否收藏该文章
     */
    boolean isCollect(Long articleId, Long userId);

    /**
     * 查询文章收藏总数
     */
    Long getCollectCount(Long articleId);

    /**
     * 分页查询用户的收藏列表
     */
    List<ArticleCollect> getUserCollectList(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 查询用户收藏总数（分页用）
     */
    Long getUserCollectTotal(Long userId);
}