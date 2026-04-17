package com.blog.mapper;

import com.blog.entity.ArticleCollect;

/**
* @author 38289
* @description 针对表【article_collect(文章收藏表)】的数据库操作Mapper
* @createDate 2026-04-17 11:27:25
* @Entity com.blog.entity.ArticleCollect
*/
public interface ArticleCollectMapper {

    int deleteByPrimaryKey(Long id);

    int insert(ArticleCollect record);

    int insertSelective(ArticleCollect record);

    ArticleCollect selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(ArticleCollect record);

    int updateByPrimaryKey(ArticleCollect record);

}
