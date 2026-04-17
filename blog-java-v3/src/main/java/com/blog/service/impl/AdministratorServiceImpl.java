package com.blog.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.commom.model.dto.LoginDTO;
import com.blog.commom.model.vo.AdminVO;
import com.blog.commom.result.Result;
import com.blog.commom.util.JwtUtils;
import com.blog.commom.util.PasswordUtil;
import com.blog.entity.Admin;
import com.blog.mapper.AdministratorMapper;
import com.blog.service.AdministratorService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.TimeUnit;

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

    // 注入你已有的JwtUtils工具类
    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result login(LoginDTO dto) {
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getUsername, dto.getUserAccount());

        Admin admin = administratorMapper.selectOne(wrapper);
        if (admin == null) {
            return Result.error("账号不存在");
        }

        // 密码匹配（使用你已有的PasswordUtil）
        if (!PasswordUtil.matches(dto.getPassword(), admin.getPassword())) {
            return Result.error("密码错误");
        }

        if (admin.getStatus() == 0) {
            return Result.error("账号已禁用");
        }

        // ============ 核心：生成JWT Token ============
        // 1. 构建Token负载（存储管理员ID，和短信登录逻辑一致）
        Map<String, Object> claims = Map.of("adminId", admin.getId());
        // 2. 生成Token（主题设为"admin"区分管理员/普通用户）
        String token = jwtUtils.generateToken(claims, "admin");

        // 把管理员信息存入 Redis（和你拦截器读取的 key 完全对应）
        stringRedisTemplate.opsForValue().set(
                "login:admin:" + admin.getId(),    // key
                JSON.toJSONString(admin),          // 用户信息
                30, TimeUnit.MINUTES               // 30分钟过期
        );
        // 3. 构建返回VO（过滤password，只返回必要信息+Token）
        AdminVO loginVO = AdminVO.builder()
                .token(token)
                .id(admin.getId())
                .username(admin.getUsername())
                .nickname(admin.getNickname())
                .avatar(admin.getAvatar())
                .adminType(admin.getAdminType())
                .status(admin.getStatus())
                .createTime(admin.getCreateTime())
                .build();

        // 返回VO（不再直接返回Admin实体，避免敏感字段）
        return Result.success(loginVO);
    }

    // 新增管理员时加密密码（保留原有逻辑）
    public Result<String> addAdmin(Admin admin) {
        String encodedPwd = PasswordUtil.encode(admin.getPassword());
        admin.setPassword(encodedPwd);
        administratorMapper.insert(admin);
        return Result.success("添加成功");
    }
}