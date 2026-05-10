package com.blog.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.entity.ArticleLike;
import io.lettuce.core.dynamic.annotation.Param;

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

    // 按文章+用户查询
    ArticleLike selectByArticleAndUser(@Param("articleId") Long articleId, @Param("userId") Long userId);

    // 删除点赞（取消点赞）
    int deleteByArticleAndUser(@Param("articleId") Long articleId, @Param("userId") Long userId);

    // 查询文章点赞数
    Long selectLikeCountByArticleId(@Param("articleId") Long articleId);

    IPage<ArticleLike> selectPage(Page<ArticleLike> page, @Param("articleId") Long articleId);
}
