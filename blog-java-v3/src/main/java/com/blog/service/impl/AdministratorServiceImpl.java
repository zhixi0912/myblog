package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.commom.model.dto.LoginDTO;
import com.blog.commom.result.Result;
import com.blog.commom.util.PasswordUtil;
import com.blog.entity.Admin;
import com.blog.mapper.AdministratorMapper;
import com.blog.service.AdministratorService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 管理员表 服务实现类
 * </p>
 *
 * @author 知兮
 * @since 2024-03-07
 */
@Service
public class AdministratorServiceImpl extends ServiceImpl<AdministratorMapper, Admin> implements AdministratorService {

    @Autowired
    private AdministratorMapper administratorMapper;

    @Override
    public Result    login(LoginDTO dto) {
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getUsername, dto.getUserAccount());

        Admin admin = administratorMapper.selectOne(wrapper);
        if (admin == null) {
            return Result.error("账号不存在");
        }

        // 密码匹配
        if (!PasswordUtil.matches(dto.getPassword(), admin.getPassword())) {
            return Result.error("密码错误");
        }

        if (admin.getStatus() == 0) {
            return Result.error("账号已禁用");
        }

        // 这里返回 token + 用户信息
        return Result.success(admin);
    }

    // 新增管理员时加密密码
    public Result<String> addAdmin(Admin admin) {
        // ✅ 加密明文密码
        String encodedPwd = PasswordUtil.encode(admin.getPassword());
        admin.setPassword(encodedPwd);
        administratorMapper.insert(admin);
        return Result.success("添加成功");
    }
}
