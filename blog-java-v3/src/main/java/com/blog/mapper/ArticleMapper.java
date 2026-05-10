package com.blog.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.commom.model.dto.ArticlePageQueryDTO;
import com.blog.entity.Article;
import io.lettuce.core.dynamic.annotation.Param;

import java.util.List;

/**
* @author 38289
* @description 针对表【article(文章表)】的数据库操作Mapper
* @createDate 2026-04-17 10:43:46
* @Entity com.blog.entity.Article
*/
public interface ArticleMapper extends BaseMapper<Article> {

    int deleteByPrimaryKey(Long id);

    int insert(Article record);

    int insertSelective(Article record);

    Article selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Article record);

    int updateByPrimaryKey(Article record);

    /**
     * 分页查询文章列表
     * @param dto 查询条件
     * @param start 起始行
     * @param pageSize 页大小
     * @return 文章列表
     */
    List<Article> selectArticlePage(
            @Param("dto") ArticlePageQueryDTO dto,
            @Param("start") Integer start,
            @Param("pageSize") Integer pageSize);

    /**
     * 查询符合条件的文章总数
     * @param dto 查询条件
     * @return 总记录数
     */
    Long selectArticleTotal(@Param("dto") ArticlePageQueryDTO dto);

    /**
     * 更新文章阅读量（+1）
     * @param id 文章ID
     * @return 影响行数
     */
    int incrementViewCount(@Param("id") Long id);

    /**
     * 更新文章点赞数（+1）
     * @param id 文章ID
     * @return 影响行数
     */
    int incrementLikeCount(@Param("id") Long id);

    /**
     * 更新文章收藏数（+1）
     * @param id 文章ID
     * @return 影响行数
     */
    int incrementCollectCount(@Param("id") Long id);


}
