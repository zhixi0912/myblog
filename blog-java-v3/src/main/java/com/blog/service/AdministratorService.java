package com.blog.service;

import com.blog.commom.model.dto.LoginDTO;
import com.blog.commom.result.Result;
import com.blog.entity.Admin;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 管理员表 服务类
 * </p>
 *
 * @author 知兮
 * @since 2024-03-07
 */
public interface AdministratorService extends IService<Admin> {

    Result login(LoginDTO dto);
}
