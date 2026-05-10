package com.blog.mapper;

import com.blog.entity.ArticleCollect;
import io.lettuce.core.dynamic.annotation.Param;

import java.util.List;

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

    // 按文章+用户查询
    ArticleCollect selectByArticleAndUser(@Param("articleId") Long articleId, @Param("userId") Long userId);

    // 删除收藏（取消收藏）
    int deleteByArticleAndUser(@Param("articleId") Long articleId, @Param("userId") Long userId);

    // 查询文章收藏数
    Long selectCollectCountByArticleId(@Param("articleId") Long articleId);

    // 查询用户收藏列表
    List<ArticleCollect> selectCollectByUserId(
            @Param("userId") Long userId,
            @Param("start") Integer start,
            @Param("pageSize") Integer pageSize);

    // 查询用户收藏总数
    Long selectCollectTotalByUserId(@Param("userId") Long userId);

    int updateCollectCount(@Param("articleId") Long articleId, @Param("collectCount") Long collectCount);


}
