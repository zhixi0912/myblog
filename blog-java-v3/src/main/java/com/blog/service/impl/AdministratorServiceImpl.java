package com.blog.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.commom.model.dto.LoginDTO;
import com.blog.commom.model.vo.AdminVO;
import com.blog.commom.model.vo.TokenVO;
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

import java.util.Date;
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
        wrapper.eq(Admin::getUsername, dto.getUsername());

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

        // ============ 核心改造：生成Token并计算过期时间 ============
        // 1. 构建Token负载
        Map<String, Object> claims = Map.of("adminId", admin.getId());
        // 2. 生成Token（主题设为"admin"）
        String token = jwtUtils.generateToken(claims, "admin");

        // 3. 计算过期时间（秒）：JWT过期时间 - 当前时间
        Date expirationDate = jwtUtils.parseToken(token).getExpiration();
        long expiresIn = (expirationDate.getTime() - System.currentTimeMillis()) / 1000;

        // 4. 管理员信息存入Redis（保留原有逻辑，不影响返回结果）
        stringRedisTemplate.opsForValue().set(
                "login:admin:" + admin.getId(),
                JSON.toJSONString(admin),
                30, TimeUnit.MINUTES
        );

        // 5. 构建仅包含token相关的返回VO
        TokenVO tokenVO = TokenVO.builder()
                .token(token)
                .tokenType("Bearer") // 固定为Bearer（符合JWT规范）
                .expiresIn(expiresIn)
                .build();

        // 返回精简后的VO
        return Result.success(tokenVO);
    }

    // 新增管理员时加密密码（保留原有逻辑）
    public Result<String> addAdmin(Admin admin) {
        String encodedPwd = PasswordUtil.encode(admin.getPassword());
        admin.setPassword(encodedPwd);
        administratorMapper.insert(admin);
        return Result.success("添加成功");
    }
}