package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.*;
import com.blog.commom.model.dto.LoginDTO;
import com.blog.commom.model.dto.UserSmsLoginDTO;
import com.blog.commom.model.vo.UserLoginVO;
import com.blog.commom.result.Result;
import com.blog.commom.util.JwtUtils;
import com.blog.entity.AdminWechat;
import com.blog.entity.User;
import com.blog.mapper.AdminWechatMapper;
import com.blog.mapper.AdministratorMapper;
import com.blog.mapper.UserMapper;
import com.blog.service.UserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;


import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author 知兮
 * @since 2024-02-03
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserMapper userMapper;
    // 补充注入（否则微信登录会空指针）
    @Autowired
    private AdminWechatMapper adminWechatMapper;
    @Autowired
    private AdministratorMapper administratorMapper;
    private final JwtUtils jwtUtils;
    private final StringRedisTemplate stringRedisTemplate;

    // 构造方法补充参数
    public UserServiceImpl(UserMapper userMapper,
                           JwtUtils jwtUtils,
                           StringRedisTemplate stringRedisTemplate,
                           AdminWechatMapper adminWechatMapper,
                           AdministratorMapper administratorMapper) {
        this.userMapper = userMapper;
        this.jwtUtils = jwtUtils;
        this.stringRedisTemplate = stringRedisTemplate;
        this.adminWechatMapper = adminWechatMapper;
        this.administratorMapper = administratorMapper;
    }


    @Override
    public UserLoginVO smsLogin(UserSmsLoginDTO userSmsLoginDTO) {
        // 校验验证码是否存在
        HashOperations<String, String, String> hashOps = stringRedisTemplate.opsForHash();
        String captcha = hashOps.get("login:sms:captcha:" + userSmsLoginDTO.getPhone(), "captcha");

        if (StringUtils.isEmpty(captcha)) {
            log.error("手机号 {} 的验证码不存在或已过期", userSmsLoginDTO.getPhone());
            throw new CaptchaErrorException(ResultEnum.USER_CAPTCHA_NOT_EXIST);
        }

        // 查询用户是否已注册
        User loginUser = new LambdaQueryChainWrapper<>(userMapper).eq(User::getPhone, userSmsLoginDTO.getPhone()).one();

        // 如果未注册则进行注册
        if (Objects.isNull(loginUser)) {
            loginUser = register(userSmsLoginDTO.getPhone());
        }

        // 校验验证码是否正确
        if (!userSmsLoginDTO.getCaptcha().equals(captcha)) {
            log.error("手机号 {} 的验证码错误", userSmsLoginDTO.getPhone());
            throw new CaptchaErrorException(ResultEnum.AUTH_CODE_ERROR);
        }
        //判断用户是否被禁用
        if (loginUser.getStatus() == 0) {
            throw new AccountForbiddenException(ResultEnum.USER_ACCOUNT_FORBIDDEN);
        }
        log.info("手机号 {} 用户登录成功", userSmsLoginDTO.getPhone());

        return UserLoginVO.builder()
                .token(jwtUtils.generateToken(Map.of("userId", loginUser.getId()), "user"))
                .userName(loginUser.getNickname())
                .build();
    }



    private User register(String phone) {
        User user = new User();
        user.setPhone(phone);
        user.getNickname();
        user.setStatus(1);
        if (userMapper.insert(user) < 1) {
            log.error("手机号 {} 用户注册失败！", phone);
            throw new AccountRegisterFailException(ResultEnum.USER_REGISTER_FAIL);
        }
        log.info("手机号 {} 用户注册成功", phone);
        return user;
    }

    @Override
    public Result loginByWechat(LoginDTO dto) {
        // 1. 通过 code 获取 openid（你自己实现微信工具类）
        String openid = getOpenid(dto.getWxCode());

        // 2. 先看是否是 管理员
        LambdaQueryWrapper<AdminWechat> awQw = new LambdaQueryWrapper<>();
        awQw.eq(AdminWechat::getOpenid, openid);
        AdminWechat adminWechat = adminWechatMapper.selectOne(awQw);

        if (adminWechat != null) {
            // 管理员登录
            return Result.success(administratorMapper.selectById(adminWechat.getAdminId()));
        }

        // 3. 普通用户
        LambdaQueryWrapper<User> userQw = new LambdaQueryWrapper<>();
        userQw.eq(User::getOpenid, openid);
        User user = userMapper.selectOne(userQw);

        if (user != null) {
            return Result.success(user);
        }

        // 4. 自动注册
        User newUser = new User();
        newUser.setOpenid(openid);
        newUser.setStatus(1);
        userMapper.insert(newUser);

        return Result.success(newUser);
    }

    private String getOpenid(String code) {
        // 替换成真实微信获取 openid 逻辑
        return "wx_openid_" + code;
    }

}
