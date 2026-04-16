package com.blog.service.impl;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.*;
import com.blog.commom.model.dto.LoginDTO;
import com.blog.commom.model.dto.UserSmsLoginDTO;
import com.blog.commom.model.vo.AdminLoginVO;
import com.blog.commom.model.vo.UserLoginVO;
import com.blog.commom.result.Result;
import com.blog.commom.util.JwtUtils;
import com.blog.commom.util.WechatLoginUtil;
import com.blog.entity.Admin;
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
    @Autowired
    private WechatLoginUtil wechatLoginUtil;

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
        // 1. 校验微信code
        if (StringUtils.isEmpty(dto.getWxCode())) {
            return Result.error("微信授权code不能为空");
        }

        // 2. 调用微信接口获取openid
        JSONObject wechatUserInfo = wechatLoginUtil.getWechatUserInfo(dto.getWxCode());
        String openid = wechatUserInfo.getStr("openid");
        String unionid = wechatUserInfo.getStr("unionid");

        // 3. 先查是否是管理员绑定的微信
        LambdaQueryWrapper<AdminWechat> awQw = new LambdaQueryWrapper<>();
        awQw.eq(AdminWechat::getOpenid, openid);
        AdminWechat adminWechat = adminWechatMapper.selectOne(awQw);

        if (adminWechat != null) {
            // 3.1 管理员微信登录：查询管理员信息 + 生成Token
            Admin admin = administratorMapper.selectById(adminWechat.getAdminId());
            if (admin == null || admin.getStatus() == 0) {
                return Result.error("管理员账号不存在或已禁用");
            }
            // 生成管理员Token（和账密登录逻辑一致）
            String token = jwtUtils.generateToken(Map.of("adminId", admin.getId()), "admin");
            // 封装返回VO（过滤敏感字段）
            AdminLoginVO vo = AdminLoginVO.builder()
                    .token(token)
                    .id(admin.getId())
                    .username(admin.getUsername())
                    .nickname(admin.getNickname())
                    .avatar(admin.getAvatar())
                    .adminType(admin.getAdminType())
                    .status(admin.getStatus())
                    .createTime(admin.getCreateTime())
                    .build();
            return Result.success(vo);
        }

        // 4. 普通访客微信登录：先查是否已绑定
        LambdaQueryWrapper<User> userQw = new LambdaQueryWrapper<>();
        userQw.eq(User::getOpenid, openid);
        User user = userMapper.selectOne(userQw);

        if (user != null) {
            // 4.1 访客已绑定：生成Token返回
            if (user.getStatus() == 0) {
                return Result.error("访客账号已禁用");
            }
            String token = jwtUtils.generateToken(Map.of("userId", user.getId()), "user");
            UserLoginVO vo = UserLoginVO.builder()
                    .token(token)
                    .userName(user.getNickname())
                    .build();
            return Result.success(vo);
        }

        // 5. 访客未绑定：自动注册 + 绑定微信
        User newUser = new User();
        newUser.setOpenid(openid);
        newUser.setNickname("微信用户_" + openid.substring(0, 8)); // 默认昵称
        newUser.setAvatar(wechatUserInfo.getStr("avatarUrl")); // 微信头像（小程序返回）
        newUser.setStatus(1); // 启用状态
        if (userMapper.insert(newUser) < 1) {
            log.error("微信用户注册失败，openid：{}", openid);
            return Result.error("微信登录失败：注册账号失败");
        }

        // 5.1 绑定微信（可选，也可只存在user表的openid字段）
        AdminWechat newAdminWechat = new AdminWechat();
        newAdminWechat.setUserId(newUser.getId());
        newAdminWechat.setOpenid(openid);
        newAdminWechat.setUnionid(unionid);
        adminWechatMapper.insert(newAdminWechat);

        // 5.2 生成Token返回
        String token = jwtUtils.generateToken(Map.of("userId", newUser.getId()), "user");
        UserLoginVO vo = UserLoginVO.builder()
                .token(token)
                .userName(newUser.getNickname())
                .build();
        log.info("微信用户注册并登录成功，openid：{}", openid);
        return Result.success(vo);
    }

    // 新增：管理员绑定微信接口（后台管理用，按需实现）
    public Result bindWechat(Long adminId, String wxCode) {
        JSONObject wechatUserInfo = wechatLoginUtil.getWechatUserInfo(wxCode);
        String openid = wechatUserInfo.getStr("openid");
        // 检查openid是否已绑定
        LambdaQueryWrapper<AdminWechat> qw = new LambdaQueryWrapper<>();
        qw.eq(AdminWechat::getOpenid, openid);
        if (adminWechatMapper.selectCount(qw) > 0) {
            return Result.error("该微信已绑定其他账号");
        }
        // 绑定管理员
        AdminWechat adminWechat = new AdminWechat();
        adminWechat.setAdminId(adminId);
        adminWechat.setOpenid(openid);
        adminWechat.setUnionid(wechatUserInfo.getStr("unionid"));
        adminWechatMapper.insert(adminWechat);
        return Result.success("微信绑定成功");
    }

    private String getOpenid(String code) {
        // 替换成真实微信获取 openid 逻辑
        return "wx_openid_" + code;
    }

}
