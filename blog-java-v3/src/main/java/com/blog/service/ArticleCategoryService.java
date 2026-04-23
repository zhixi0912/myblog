package com.blog.service;


import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.ArticleCategoryDTO;
import com.blog.commom.model.dto.PageQueryDTO;
import com.blog.commom.model.vo.ArticleCategoryVO;
import jakarta.servlet.http.HttpServletRequest;


import java.util.List;

public interface ArticleCategoryService {
    void addCategory(ArticleCategoryDTO dto, HttpServletRequest request);
    void editCategory(ArticleCategoryDTO dto);
    void deleteCategory(String attrGroupIds);
    PageInfo<ArticleCategoryVO, ?> pageCategory(PageQueryDTO dto);
    List<ArticleCategoryVO> listAllCategory();
    ArticleCategoryVO getCategoryById(Long id);
}

