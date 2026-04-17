package com.blog.mapper;

import com.blog.entity.ArticleShare;
import io.lettuce.core.dynamic.annotation.Param;

/**
* @author 38289
* @description 针对表【article_share(文章分享表)】的数据库操作Mapper
* @createDate 2026-04-17 11:27:50
* @Entity com.blog.entity.ArticleShare
*/
public interface ArticleShareMapper {

    int deleteByPrimaryKey(Long id);

    int insert(ArticleShare record);

    int insertSelective(ArticleShare record);

    ArticleShare selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(ArticleShare record);

    int updateByPrimaryKey(ArticleShare record);

    // 查询文章分享数
    Long selectShareCountByArticleId(@Param("articleId") Long articleId);
}
