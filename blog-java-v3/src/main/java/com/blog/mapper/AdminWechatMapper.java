package com.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.entity.AdminWechat;

/**
* @author jiangchuan
* @description 针对表【admin_wechat(微信账号绑定表（关联管理员/访客）)】的数据库操作Mapper
* @createDate 2026-04-16 21:17:59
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
