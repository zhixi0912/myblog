package com.blog.commom.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.entity.Admin;
import com.blog.mapper.AdministratorMapper;
import com.blog.commom.util.PasswordUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 项目启动时自动初始化超级管理员
 * 若已存在则跳过，不存在则插入
 */
@Slf4j
@Component
public class AdminInitializer implements CommandLineRunner {

    @Autowired
    private AdministratorMapper administratorMapper;

    @Override
    public void run(String... args) {
        // 1. 定义超级管理员用户名（唯一标识）
        String rootUsername = "root";

        // 2. 查询是否已存在该管理员
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getUsername, rootUsername);
        Admin existAdmin = administratorMapper.selectOne(wrapper);

        if (existAdmin != null) {
            // 3. 已存在，跳过初始化
            log.info("超级管理员 [{}] 已存在，跳过初始化", rootUsername);
            return;
        }

        // 4. 不存在，插入超级管理员
        Admin rootAdmin = new Admin();
        rootAdmin.setUsername(rootUsername);
        // 使用 Hutool BCrypt 加密初始密码（默认 123456）
        rootAdmin.setPassword(PasswordUtil.encode("admin123456"));
        rootAdmin.setNickname("超级管理员");
        rootAdmin.setAvatar("https://foruda.gitee.com/avatar/1671659833769640163/5091506_zhixi0912_1671659833.png!avatar200");
        rootAdmin.setAdminType(1); // 1-超级管理员
        rootAdmin.setStatus(1);    // 1-正常
        rootAdmin.setCreateTime(new Date());
        rootAdmin.setUpdateTime(new Date());

        // 5. 执行插入
        administratorMapper.insert(rootAdmin);
        log.info("超级管理员 [{}] 初始化成功，默认密码：admin123456", rootUsername);
    }
}

