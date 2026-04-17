package com.blog.mapper;

import com.blog.entity.ArticleCategory;

/**
* @author jiangchuan
* @description 针对表【article_category(文章分类表)】的数据库操作Mapper
* @createDate 2026-04-17 08:52:46
* @Entity com.blog.entity.ArticleCategory
*/
public interface ArticleCategoryMapper {

    int deleteByPrimaryKey(Long id);

    int insert(ArticleCategory record);

    int insertSelective(ArticleCategory record);

    ArticleCategory selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(ArticleCategory record);

    int updateByPrimaryKey(ArticleCategory record);

}
