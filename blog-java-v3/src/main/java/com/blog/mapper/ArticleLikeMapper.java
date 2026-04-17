package com.blog.mapper;

import com.blog.entity.ArticleLike;

/**
* @author 38289
* @description 针对表【article_like(文章点赞表)】的数据库操作Mapper
* @createDate 2026-04-17 11:27:00
* @Entity com.blog.entity.ArticleLike
*/
public interface ArticleLikeMapper {

    int deleteByPrimaryKey(Long id);

    int insert(ArticleLike record);

    int insertSelective(ArticleLike record);

    ArticleLike selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(ArticleLike record);

    int updateByPrimaryKey(ArticleLike record);

}
