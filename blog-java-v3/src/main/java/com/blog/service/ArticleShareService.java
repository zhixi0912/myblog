package com.blog.service;

import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.ArticleSharePageDTO;
import com.blog.entity.ArticleShare;

public interface ArticleShareService {
    void addShare(ArticleShare share);
    void cancelShare(Long id);
    PageInfo<ArticleShare, ArticleSharePageDTO> pageShare(ArticleSharePageDTO dto);
    Long getShareCount(Long articleId);
}
