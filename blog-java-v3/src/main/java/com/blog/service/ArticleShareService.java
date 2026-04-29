package com.blog.service;

import com.blog.entity.ArticleShare;
import java.util.List;

public interface ArticleShareService {
    void addShare(ArticleShare share);
    void cancelShare(Long id);
    List<ArticleShare> getSharePage(Long articleId, Integer pageNum, Integer pageSize);
    Long getShareCount(Long articleId);
}