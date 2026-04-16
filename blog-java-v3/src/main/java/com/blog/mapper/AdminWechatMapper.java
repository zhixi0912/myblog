package com.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.entity.AdminWechat;

/**
* @author jiangchuan
* @description 针对表【admin_wechat(管理员微信关联表)】的数据库操作Mapper
* @createDate 2026-04-16 16:27:36
* @Entity com.blog.entity.AdminWechat
*/
public interface AdminWechatMapper extends BaseMapper<AdminWechat> {

    int deleteByPrimaryKey(Long id);

    int insert(AdminWechat record);

    int insertSelective(AdminWechat record);

    AdminWechat selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(AdminWechat record);

    int updateByPrimaryKey(AdminWechat record);

}
