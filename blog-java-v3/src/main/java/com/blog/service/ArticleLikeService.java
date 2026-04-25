package com.blog.service;

import com.baomidou.mybatisplus.core.metadata.IPage;

import com.blog.commom.model.dto.LikeQueryDTO;
import com.blog.entity.ArticleLike;

public interface ArticleLikeService {

    /**
     * 点赞 / 取消点赞
     */
    boolean likeOrUnlike(Long articleId, Long userId);

    /**
     * 分页查询点赞列表（按文章ID）
     */
    IPage<ArticleLike> getLikePage(LikeQueryDTO queryDTO);

    /**
     * 查询文章点赞数
     */
    Long getLikeCount(Long articleId);

    /**
     * 查询当前用户是否点赞
     */
    boolean isLike(Long articleId, Long userId);
}
