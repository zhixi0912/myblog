package com.blog.mapper;

import com.blog.commom.model.dto.ArticleSharePageDTO;
import com.blog.entity.ArticleShare;
import org.apache.ibatis.annotations.Param;

import java.util.List;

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

    // 分页查询
    List<ArticleShare> selectSharePage(
            @Param("dto") ArticleSharePageDTO dto,
            @Param("start") Integer start,
            @Param("pageSize") Integer pageSize
    );

    // 查询总数
    Long selectShareTotal(@Param("dto") ArticleSharePageDTO dto);
}
