package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.ArticleCategoryDTO;
import com.blog.commom.model.dto.PageQueryDTO;
import com.blog.commom.model.vo.ArticleCategoryVO;
import com.blog.commom.util.AdminPermissionUtil;
import com.blog.controller.ArticleController;
import com.blog.entity.Admin;
import com.blog.entity.Article;
import com.blog.entity.ArticleCategory;
import com.blog.mapper.AdministratorMapper;
import com.blog.mapper.ArticleCategoryMapper;
import com.blog.mapper.ArticleMapper;
import com.blog.service.ArticleCategoryService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArticleCategoryServiceImpl implements ArticleCategoryService {

    @Resource
    private ArticleCategoryMapper articleCategoryMapper;

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private AdministratorMapper adminMapper;

    @Autowired
    private AdminPermissionUtil permissionUtil;
    // 新增、编辑、删除方法保留（逻辑不变）
    @Override
    public void addCategory(ArticleCategoryDTO dto, HttpServletRequest request) {

        Long adminId = permissionUtil.checkSuperAdmin(request);

        // 1. 校验分类名称是否重复
        Long nameCount = articleCategoryMapper.selectCategoryTotal(
                new PageQueryDTO() {{ setName(dto.getName()); }}
        );
        if (nameCount > 0) {
            throw new BusinessException(ResultEnum.DATA_ALREADY_EXISTED);
        }

        // 2. 校验父分类
        if (dto.getParentId() != 0) {
            ArticleCategory parent = articleCategoryMapper.selectByPrimaryKey(dto.getParentId());
            if (parent == null || dto.getId() != null && dto.getId().equals(dto.getParentId())) {
                throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
            }
        }

        // 3. 保存
        ArticleCategory category = new ArticleCategory();
        BeanUtils.copyProperties(dto, category);
        category.setCreateTime(new Date());
        category.setUpdateTime(new Date());
        category.setCreatedBy(adminId);
        articleCategoryMapper.insert(category);
    }

    @Override
    public void editCategory(ArticleCategoryDTO dto) {
        // 1. 校验分类存在
        ArticleCategory exist = articleCategoryMapper.selectByPrimaryKey(dto.getId());
        if (exist == null) {
            throw new BusinessException(ResultEnum.RESULT_DATA_NONE);
        }

        // 2. 校验名称重复（排除自身）
        PageQueryDTO nameQuery = new PageQueryDTO();
        nameQuery.setName(dto.getName());
        Long nameCount = articleCategoryMapper.selectCategoryTotal(nameQuery);
        if (nameCount > 0 && !exist.getName().equals(dto.getName())) {
            throw new BusinessException(ResultEnum.DATA_ALREADY_EXISTED);
        }

        // 3. 校验父分类
        if (dto.getParentId() != 0) {
            ArticleCategory parent = articleCategoryMapper.selectByPrimaryKey(dto.getParentId());
            if (parent == null || dto.getId().equals(dto.getParentId())) {
                throw new BusinessException(ResultEnum.PARAM_IS_INVALID);
            }
        }

        // 4. 更新
        ArticleCategory category = new ArticleCategory();
        BeanUtils.copyProperties(dto, category);
        category.setUpdateTime(new Date());
        articleCategoryMapper.updateByPrimaryKeySelective(category);
    }

    @Override
    public void deleteCategory(String attrGroupIds) {
        List<Long> idList = Arrays.stream(attrGroupIds.split(","))
                .map(Long::valueOf)
                .toList();

        for (Long id : idList) {
            // 1. 校验分类存在（用BaseMapper的selectById，替代selectByPrimaryKey也可以）
            ArticleCategory category = articleCategoryMapper.selectById(id);
            if (category == null) {
                throw new BusinessException(ResultEnum.RESULT_DATA_NONE);
            }

            // 2. 校验子分类（BaseMapper原生selectCount，无XML依赖）
            LambdaQueryWrapper<ArticleCategory> childQuery = new LambdaQueryWrapper<>();
            childQuery.eq(ArticleCategory::getParentId, id);
            Long childCount = articleCategoryMapper.selectCount(childQuery);
            if (childCount > 0) {
                throw new BusinessException(ResultEnum.BUSINESS_ERROR, "该分类下存在子分类，禁止删除");
            }

            // 3. 校验文章（BaseMapper原生selectCount，无XML依赖）
            LambdaQueryWrapper<Article> articleQuery = new LambdaQueryWrapper<>();
            articleQuery.eq(Article::getCategoryId, id);
            Long articleCount = articleMapper.selectCount(articleQuery); // 现在走BaseMapper的方法
            if (articleCount > 0) {
                throw new BusinessException(ResultEnum.BUSINESS_ERROR, "该分类下存在文章，无法删除");
            }

            // 4. 执行删除（用BaseMapper的deleteById，更优雅）
            articleCategoryMapper.deleteById(id);
        }
    }

    // ========== 核心：直接实现PageInfo分页，无转换 ==========
    @Override
    public PageInfo<ArticleCategoryVO, ?> pageCategory(PageQueryDTO dto) {
        // 1. 分页参数兜底
        int pageNum = dto.getPageNum() == null || dto.getPageNum() <= 0 ? 1 : dto.getPageNum();
        int pageSize = dto.getPageSize() == null || dto.getPageSize() <= 0 ? 10 : dto.getPageSize();
        // 计算起始行：(页码-1)*页大小
        int start = (pageNum - 1) * pageSize;

        // 2. 查询分页数据列表
        List<ArticleCategory> categoryList = articleCategoryMapper.selectCategoryPage(dto, start, pageSize);
        // 3. 查询总记录数
        Long total = articleCategoryMapper.selectCategoryTotal(dto);

        // 4. Entity转VO
        List<ArticleCategoryVO> voList = categoryList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        // 5. 直接封装PageInfo返回（无任何转换）
        return new PageInfo<>(voList, total, pageNum, pageSize);
    }

    // 其他方法保留
    @Override
    public List<ArticleCategoryVO> listAllCategory() {
        PageQueryDTO queryDTO = new PageQueryDTO();
        queryDTO.setStatus(1); // 仅查询启用状态
        // 查所有启用分类（不分页）
        List<ArticleCategory> list = articleCategoryMapper.selectCategoryPage(queryDTO, 0, Integer.MAX_VALUE);
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public ArticleCategoryVO getCategoryById(Long id) {
        ArticleCategory category = articleCategoryMapper.selectByPrimaryKey(id);
        if (category == null) {
            throw new BusinessException(ResultEnum.RESULT_DATA_NONE);
        }
        return convertToVO(category);
    }

    // VO转换工具方法
    private ArticleCategoryVO convertToVO(ArticleCategory category) {
        ArticleCategoryVO vo = new ArticleCategoryVO();
        BeanUtils.copyProperties(category, vo);

        // 补充父分类名称
        if (category.getParentId() != 0) {
            ArticleCategory parent = articleCategoryMapper.selectByPrimaryKey(category.getParentId());
            vo.setParentName(parent != null ? parent.getName() : "未知");
        } else {
            vo.setParentName("顶级分类");
        }

        // 补充状态名称
        vo.setStatusName(category.getStatus() == 1 ? "启用" : "禁用");
        if (category.getCreatedBy() != null) {
            Admin admin = adminMapper.selectById(category.getCreatedBy());
            if (admin != null) {
                vo.setCreatedByName(admin.getNickname());
            } else {
                vo.setCreatedByName("未知用户");
            }
        } else {
            vo.setCreatedByName("无");
        }
        return vo;
    }
}
