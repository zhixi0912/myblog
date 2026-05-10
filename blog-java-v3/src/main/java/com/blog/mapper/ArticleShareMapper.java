package com.blog.mapper;

import com.blog.entity.ArticleShare;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface ArticleShareMapper {

    int insertSelective(ArticleShare record);

    int deleteByPrimaryKey(Long id);

    List<ArticleShare> selectSharePage(
            @Param("articleId") Long articleId,
            @Param("start") Integer start,
            @Param("pageSize") Integer pageSize
    );

    Long selectShareCountByArticleId(@Param("articleId") Long articleId);
}