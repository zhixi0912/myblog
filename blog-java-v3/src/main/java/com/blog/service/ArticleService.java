package com.blog.service;

import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.ArticleDTO;
import com.blog.commom.model.dto.ArticlePageQueryDTO;
import com.blog.commom.model.vo.ArticleVO;

import java.util.List;

/**
 * 文章模块Service接口
 * @author blogpro
 */
public interface ArticleService {
    /**
     * 新增文章
     */
    void addArticle(ArticleDTO dto);

    /**
     * 编辑文章
     */
    void editArticle(ArticleDTO dto);

    /**
     * 删除文章
     */
    void deleteArticle(Long id);

    /**
     * 分页查询文章列表
     */
    PageInfo<ArticleVO, ArticlePageQueryDTO> pageArticle(ArticlePageQueryDTO dto);

    /**
     * 查询文章详情（自动增加阅读量）
     */
    ArticleVO getArticleById(Long id);

    /**
     * 置顶/取消置顶文章
     */
    void updateArticleTop(Long id, Integer isTop);

    /**
     * 点赞文章
     */
    void likeArticle(Long id);

    /**
     * 收藏文章
     */
    void collectArticle(Long id);

    /**
     * 查询已发布的文章列表（前台展示）
     */
    List<ArticleVO> listPublishedArticle();
}
