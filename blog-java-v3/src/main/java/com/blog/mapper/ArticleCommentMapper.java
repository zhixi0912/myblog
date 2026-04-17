package com.blog.mapper;

import com.blog.entity.ArticleComment;

/**
* @author 38289
* @description 针对表【article_comment(文章评论表)】的数据库操作Mapper
* @createDate 2026-04-17 11:24:24
* @Entity com.blog.entity.ArticleComment
*/
public interface ArticleCommentMapper {

    int deleteByPrimaryKey(Long id);

    int insert(ArticleComment record);

    int insertSelective(ArticleComment record);

    ArticleComment selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(ArticleComment record);

    int updateByPrimaryKey(ArticleComment record);

}
