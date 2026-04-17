package com.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.commom.model.dto.PageQueryDTO;
import com.blog.entity.ArticleCategory;
import io.lettuce.core.dynamic.annotation.Param;

import java.util.List;

/**
* @author jiangchuan
* @description 针对表【article_category(文章分类表)】的数据库操作Mapper
* @createDate 2026-04-17 08:52:46
* @Entity com.blog.entity.ArticleCategory
*/
public interface ArticleCategoryMapper extends BaseMapper<ArticleCategory> {

    int deleteByPrimaryKey(Long id);

    int insert(ArticleCategory record);

    int insertSelective(ArticleCategory record);

    ArticleCategory selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(ArticleCategory record);

    int updateByPrimaryKey(ArticleCategory record);

    /**
     * 分页查询分类列表（原生SQL分页）
     * @param dto 查询条件
     * @param start 起始行（pageNum-1）*pageSize
     * @param pageSize 页大小
     * @return 分页数据列表
     */
    List<ArticleCategory> selectCategoryPage(
            @Param("dto") PageQueryDTO dto,
            @Param("start") Integer start,
            @Param("pageSize") Integer pageSize);

    /**
     * 查询符合条件的总记录数
     * @param dto 查询条件
     * @return 总记录数
     */
    Long selectCategoryTotal(@Param("dto") PageQueryDTO dto);

}
