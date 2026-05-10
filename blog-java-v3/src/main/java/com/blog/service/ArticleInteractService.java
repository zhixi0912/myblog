package com.blog.service;

import com.blog.entity.ArticleCollect;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.ArticleInteractDTO;
import com.blog.commom.model.dto.ArticleShareDTO;

public interface ArticleInteractService {
    /** 点赞/取消点赞 */
    void likeArticle(ArticleInteractDTO dto);

    /** 收藏/取消收藏 */
    void collectArticle(ArticleInteractDTO dto);

    /** 分享文章 */
    void shareArticle(ArticleShareDTO dto);

    /** 查询用户收藏列表 */
    PageInfo<ArticleCollect, ArticleInteractDTO> getUserCollectList(Long userId, Integer pageNum, Integer pageSize);

    /** 获取文章互动数（点赞/收藏/分享/评论） */
    Long getLikeCount(Long articleId);
    Long getCollectCount(Long articleId);
    Long getShareCount(Long articleId);
}