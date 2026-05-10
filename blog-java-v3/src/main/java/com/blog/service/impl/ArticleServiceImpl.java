package com.blog.service.impl;

import com.blog.commom.util.UserHolder;
import com.blog.entity.Admin;
import com.blog.entity.ArticleCategory;
import com.blog.mapper.AdministratorMapper;
import com.blog.mapper.ArticleCategoryMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.ArticleDTO;
import com.blog.commom.model.dto.ArticlePageQueryDTO;
import com.blog.commom.model.vo.ArticleVO;
import com.blog.entity.Article;
import com.blog.mapper.ArticleMapper;
import com.blog.service.ArticleService;
import org.springframework.beans.BeanUtils;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文章模块Service实现类
 * @author blogpro
 */
@Service
public class ArticleServiceImpl implements ArticleService {

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private AdministratorMapper administratorMapper;

    @Resource
    private ArticleCategoryMapper articleCategoryMapper;

    @Override
    public void addArticle(ArticleDTO dto) {
        // 1. 参数校验：已发布状态必须传发布时间
        if (dto.getCategoryId() == null) {
            throw new BusinessException(ResultEnum.PARAM_NOT_COMPLETE, "分类不能为空");
        }
//        if (dto.getStatus() == 1 && dto.getPublishTime() == null) {
//            throw new BusinessException(ResultEnum.PARAM_NOT_COMPLETE.getCode(), "已发布状态必须填写发布时间");
//        }

        // 2. 封装实体
        Article article = new Article();
        BeanUtils.copyProperties(dto, article);

        Long loginAdminId = UserHolder.getUserId();
        if (loginAdminId == null) {
            throw new BusinessException(ResultEnum.PERMISSION_EXPIRE);
        }
        article.setAuthorId(loginAdminId);

        article.setViewCount(0);
        article.setCommentCount(0);
        article.setLikeCount(0);
        article.setCollectCount(0);
        article.setShareCount(0);
        article.setCreateTime(new Date());
        article.setUpdateTime(new Date());

        if (dto.getStatus() != null && dto.getStatus() == 1) {
            article.setPublishTime(new Date());
        }
        // 3. 保存
        articleMapper.insertSelective(article);
    }

    @Override
    public void editArticle(ArticleDTO dto) {
        // 1. 校验文章存在
        Article existArticle = articleMapper.selectByPrimaryKey(dto.getId());
        if (existArticle == null) {
            throw new BusinessException(ResultEnum.RESULT_DATA_NONE);
        }

        Article article = new Article();
        BeanUtils.copyProperties(dto, article);
        article.setUpdateTime(new Date());

        if (dto.getStatus() != null && dto.getStatus() == 1) {
            if (existArticle.getPublishTime() == null) {
                article.setPublishTime(new Date());
            }
        }

        // 4. 更新
        articleMapper.updateByPrimaryKeySelective(article);
    }

    @Override
    public void deleteArticle(Long id) {
        // 1. 校验文章存在
        Article article = articleMapper.selectByPrimaryKey(id);
        if (article == null) {
            throw new BusinessException(ResultEnum.RESULT_DATA_NONE);
        }

        // 2. 删除
        articleMapper.deleteByPrimaryKey(id);
    }

    @Override
    public PageInfo<ArticleVO, ArticlePageQueryDTO> pageArticle(ArticlePageQueryDTO dto) {
        // 1. 分页参数兜底
        int pageNum = dto.getPageNum() == null || dto.getPageNum() <= 0 ? 1 : dto.getPageNum();
        int pageSize = dto.getPageSize() == null || dto.getPageSize() <= 0 ? 10 : dto.getPageSize();
        int start = (pageNum - 1) * pageSize;

        // 2. 查询分页数据和总数
        List<Article> articleList = articleMapper.selectArticlePage(dto, start, pageSize);
        Long total = articleMapper.selectArticleTotal(dto);

        // 3. Entity转VO（列表页不返回content）
        List<ArticleVO> voList = articleList.stream()
                .map(this::convertToVO)
                .peek(vo -> vo.setContent(null)) // 列表页隐藏内容
                .collect(Collectors.toList());

        // 4. 封装双泛型PageInfo（T=VO列表，Q=查询条件）
        PageInfo<ArticleVO, ArticlePageQueryDTO> pageInfo = new PageInfo<>(voList, total, pageNum, pageSize);
        pageInfo.setParams(dto); // 设置查询条件回显

        return pageInfo;
    }

    @Override
    public ArticleVO getArticleById(Long id) {
        // 1. 校验文章存在
        Article article = articleMapper.selectByPrimaryKey(id);
        if (article == null) {
            throw new BusinessException(ResultEnum.RESULT_DATA_NONE);
        }

        // 2. 阅读量+1
        articleMapper.incrementViewCount(id);

        // 3. 转换为VO（详情页返回content）
        return convertToVO(article);
    }

    @Override
    public void updateArticleTop(Long id, Integer isTop) {
        // 1. 校验参数
        if (id == null || isTop == null || (isTop != 0 && isTop != 1)) {
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
        }

        // 2. 校验文章存在
        Article article = articleMapper.selectByPrimaryKey(id);
        if (article == null) {
            throw new BusinessException(ResultEnum.RESULT_DATA_NONE);
        }

        // 3. 更新置顶状态
        Article updateArticle = new Article();
        updateArticle.setId(id);
        updateArticle.setIsTop(isTop);
        updateArticle.setUpdateTime(new Date());
        articleMapper.updateByPrimaryKeySelective(updateArticle);
    }

    @Override
    public void likeArticle(Long id) {
        // 1. 校验文章存在
        if (articleMapper.selectByPrimaryKey(id) == null) {
            throw new BusinessException(ResultEnum.RESULT_DATA_NONE);
        }

        // 2. 点赞数+1
        articleMapper.incrementLikeCount(id);
    }

    @Override
    public void collectArticle(Long id) {
        // 1. 校验文章存在
        if (articleMapper.selectByPrimaryKey(id) == null) {
            throw new BusinessException(ResultEnum.RESULT_DATA_NONE);
        }

        // 2. 收藏数+1
        articleMapper.incrementCollectCount(id);
    }

    @Override
    public List<ArticleVO> listPublishedArticle() {
        // 查询已发布的文章（不分页）
        ArticlePageQueryDTO dto = new ArticlePageQueryDTO();
        dto.setStatus(1); // 1=已发布
        List<Article> articleList = articleMapper.selectArticlePage(dto, 0, Integer.MAX_VALUE);

        // 转换为VO
        return articleList.stream()
                .map(this::convertToVO)
                .peek(vo -> vo.setContent(null)) // 列表页隐藏内容
                .collect(Collectors.toList());
    }

    // ========== 工具方法：Entity转VO ==========
    private ArticleVO convertToVO(Article article) {
        ArticleVO vo = new ArticleVO();
        BeanUtils.copyProperties(article, vo);
        if (article.getCategoryId() != null) {
            // 有值：Long转String（无精度丢失）
            vo.setCategoryId(article.getCategoryId().toString());
        } else {
            // 无值：兜底为空字符串（而非null，前端更好处理）
            vo.setCategoryId("");
            // 或保留null：vo.setCategoryId(null);
        }
        if (article.getCategoryId() != null) {
            // 从分类表查询分类名称
            ArticleCategory category = articleCategoryMapper.selectById(article.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName()); // 赋值真实分类名称
            } else {
                vo.setCategoryName("未分类"); // 兜底，不再是"未知分类"
            }
        } else {
            vo.setCategoryName("未分类"); // 无分类ID时的兜底值
        }
        if (article.getAuthorId() != null) {
            // 检查adminMapper的selectById是否能正确查询（重点！）
            Admin admin = administratorMapper.selectById(article.getAuthorId());
            if (admin != null) {
                // 确认数据库中nickname字段有值（截图中是「超级管理员」）
                vo.setAuthorName(admin.getNickname());
            } else {
                vo.setAuthorName("未知作者");
            }
        } else {
            vo.setAuthorName("未知作者");
        }
        // 补充状态名称
        vo.setStatusName(article.getStatus() == 1 ? "已发布" : "草稿");

        // 补充置顶名称
        vo.setIsTopName(article.getIsTop() == 1 ? "是" : "否");

        return vo;
    }
}
