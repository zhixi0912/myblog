package com.blog.mapper;

import com.blog.entity.Admin;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.lettuce.core.dynamic.annotation.Param;

/**
 * <p>
 * 管理员表 Mapper 接口
 * </p>
 *
 * @author 知兮
 * @since 2024-03-07
 */
public interface AdministratorMapper extends BaseMapper<Admin> {
    int deleteByPrimaryKey(Long id);

    int insert(Admin record);

    int insertSelective(Admin record);

    Admin selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Admin record);

    int updateByPrimaryKey(Admin record);
    // 根据ID查询管理员（含类型）
    Admin selectAdminById(@Param("id") Long id);

    // 校验是否为超级管理员
    Integer checkSuperAdmin(@Param("id") Long id);
}
