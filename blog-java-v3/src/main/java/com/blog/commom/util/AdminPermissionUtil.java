package com.blog.commom.util;

import com.blog.commom.enumerate.AdminTypeEnum;
import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.entity.Admin;
import com.blog.mapper.AdministratorMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AdminPermissionUtil {
    @Autowired
    private AdministratorMapper administratorMapper;
    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 校验当前登录管理员是否为超级管理员
     * @param request 请求对象（含Token）
     * @return 当前超级管理员ID
     * @throws BusinessException 权限不足时抛出
     */
    public Long checkSuperAdmin(HttpServletRequest request) {
        // 1. 解析Token
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            throw new BusinessException(ResultEnum.PERMISSION_EXPIRE);
        }
        token = token.substring("Bearer ".length());
        Long currentAdminId = jwtUtils.parseToken(token).get("adminId", Long.class);

        // 2. 查询管理员信息
        Admin currentAdmin = administratorMapper.selectById(currentAdminId);
        if (currentAdmin == null) {
            throw new BusinessException(ResultEnum.CANNOT_EDIT_SUPER_ADMIN);
        }

        // 3. 校验超级管理员
        if (!AdminTypeEnum.SUPER_ADMIN.getCode().equals(currentAdmin.getAdminType())) {
            throw new BusinessException(ResultEnum.PERMISSION_UNAUTHORIZED);
        }

        return currentAdminId;
    }

    /**
     * 校验被操作的管理员是否为普通管理员（禁止操作超级管理员）
     * @param adminId 被操作管理员ID
     * @throws BusinessException 非法操作时抛出
     */
    public void checkNormalAdmin(Long adminId) {
        Admin admin = administratorMapper.selectById(adminId);
        if (admin == null) {
            throw new BusinessException(ResultEnum.ADMIN_NOT_FOUND);
        }
        if (AdminTypeEnum.SUPER_ADMIN.getCode().equals(admin.getAdminType())) {
            throw new BusinessException(ResultEnum.CANNOT_EDIT_SUPER_ADMIN);
        }
    }

    /**
     * 校验是否登录（所有管理员均可访问）
     */
    public Long checkLogin(HttpServletRequest request) {
        // 1. 解析Token
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            throw new BusinessException(ResultEnum.PERMISSION_EXPIRE);
        }
        token = token.substring("Bearer ".length());
        Long currentAdminId = jwtUtils.parseToken(token).get("adminId", Long.class);

        // 2. 查询是否存在
        Admin currentAdmin = administratorMapper.selectById(currentAdminId);
        if (currentAdmin == null) {
            throw new BusinessException(ResultEnum.ADMIN_NOT_FOUND);
        }

        return currentAdminId;
    }
}