package com.blog.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blog.commom.model.dto.LikeQueryDTO;
import com.blog.entity.ArticleLike;

public interface ArticleLikeService {

    /**
     * 点赞 / 取消点赞（核心 toggle）
     */
    boolean likeOrUnlike(Long articleId, Long userId);

    /**
     * 分页查询文章点赞列表
     */
    IPage<ArticleLike> getLikePage(LikeQueryDTO queryDTO);

    /**
     * 查询文章点赞数量
     */
    Long getLikeCount(Long articleId);
}