package com.blog.service.impl;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.*;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.LoginDTO;
import com.blog.commom.model.dto.UserQueryDTO;
import com.blog.commom.model.dto.UserRegisterDTO; // 新增注册DTO
import com.blog.commom.model.dto.UserSmsLoginDTO;
import com.blog.commom.model.vo.TokenVO;
import com.blog.commom.model.vo.UserVO;
import com.blog.commom.result.Result;
import com.blog.commom.util.JwtUtils;
import com.blog.commom.util.PasswordUtil; // 新增密码工具
import com.blog.commom.util.WechatLoginUtil;
import com.blog.entity.Admin;
import com.blog.entity.AdminWechat;
import com.blog.entity.User;
import com.blog.mapper.AdminWechatMapper;
import com.blog.mapper.AdministratorMapper;
import com.blog.mapper.UserMapper;
import com.blog.service.UserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.RegExUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户表 服务实现类（新增手机号/邮箱注册功能）
 * </p>
 *
 * @author 知兮
 * @since 2024-02-03
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    // 手机号/邮箱正则
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$");

    private final UserMapper userMapper;
    @Autowired
    private AdminWechatMapper adminWechatMapper;
    @Autowired
    private AdministratorMapper administratorMapper;
    private final JwtUtils jwtUtils;
    private final StringRedisTemplate stringRedisTemplate;
    @Autowired
    private WechatLoginUtil wechatLoginUtil;

    // 构造方法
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

    // ===================== 新增：普通访客自主注册 =====================
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result register(UserRegisterDTO dto) {
        // 1. 校验账号类型（手机号/邮箱）
        String phone = null;
        String email = null;
        if (PHONE_PATTERN.matcher(dto.getAccount()).matches()) {
            phone = dto.getAccount();
            // 校验手机号验证码
            validateCaptcha("phone", phone, dto.getCaptcha());
            // 校验手机号是否已注册
            if (new LambdaQueryChainWrapper<>(userMapper).eq(User::getPhone, phone).exists()) {
                throw new BusinessException(ResultEnum.USER_PHONE_EXIST);
            }
        } else if (EMAIL_PATTERN.matcher(dto.getAccount()).matches()) {
            email = dto.getAccount();
            // 校验邮箱验证码（逻辑同短信验证码，需提前实现邮箱发验证码接口）
            validateCaptcha("email", email, dto.getCaptcha());
            // 校验邮箱是否已注册
            if (new LambdaQueryChainWrapper<>(userMapper).eq(User::getEmail, email).exists()) {
                throw new BusinessException(ResultEnum.USER_EMAIL_EXIST);
            }
        } else {
            throw new BusinessException(ResultEnum.USER_ACCOUNT_FORMAT_ERROR);
        }

        // 2. 构建用户对象
        User user = new User();
        user.setPhone(phone);
        user.setEmail(email);
        user.setNickname(dto.getNickname());
        // 密码加密存储
        user.setPassword(PasswordUtil.encode(dto.getPassword()));
        // 微信相关字段（快捷注册时赋值）
        if (StringUtils.isNotBlank(dto.getOpenid())) {
            // 校验openid唯一性（表已有唯一索引）
            if (new LambdaQueryChainWrapper<>(userMapper).eq(User::getOpenid, dto.getOpenid()).exists()) {
                throw new BusinessException(ResultEnum.USER_OPENID_EXIST);
            }
            user.setOpenid(dto.getOpenid());
            user.setAvatar(dto.getAvatar());
        } else {
            // 非微信注册，默认openid（避免表非空约束）
            user.setOpenid("sys_" + System.currentTimeMillis() + "_" + dto.getAccount().substring(0, 4));
        }
        user.setGender(0); // 默认未知性别
        user.setStatus(1); // 正常状态

        // 3. 插入数据库
        if (userMapper.insert(user) < 1) {
            log.error("用户注册失败，账号：{}", dto.getAccount());
            throw new AccountRegisterFailException(ResultEnum.USER_REGISTER_FAIL);
        }

        // 4. 生成注册成功后的Token（可选，注册后直接登录）
        String token = jwtUtils.generateToken(Map.of("userId", user.getId()), "user");
        Claims claims = jwtUtils.parseToken(token);
        Date expirationDate = claims.getExpiration();
        long expiresIn = (expirationDate.getTime() - System.currentTimeMillis()) / 1000;

        TokenVO tokenVO = TokenVO.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .build();

        log.info("用户注册成功，账号：{}", dto.getAccount());
        return Result.success("注册成功", tokenVO);
    }

    // ===================== 验证码校验通用方法 =====================
    private void validateCaptcha(String type, String account, String captcha) {
        HashOperations<String, String, String> hashOps = stringRedisTemplate.opsForHash();
        String cacheKey = "login:" + type + ":captcha:" + account;
        String cacheCaptcha = hashOps.get(cacheKey, "captcha");

        if (StringUtils.isEmpty(cacheCaptcha)) {
            log.error("{} {} 的验证码不存在或已过期", type, account);
            throw new CaptchaErrorException(ResultEnum.USER_CAPTCHA_NOT_EXIST);
        }

        if (!captcha.equals(cacheCaptcha)) {
            log.error("{} {} 的验证码错误", type, account);
            throw new CaptchaErrorException(ResultEnum.AUTH_CODE_ERROR);
        }

        // 验证成功后删除验证码（防止重复使用）
        stringRedisTemplate.delete(cacheKey);
    }

    // ===================== 原有：短信登录（改造适配密码字段） =====================
    @Override
    public TokenVO smsLogin(UserSmsLoginDTO userSmsLoginDTO) {
        // 校验验证码
        HashOperations<String, String, String> hashOps = stringRedisTemplate.opsForHash();
        String captcha = hashOps.get("login:sms:captcha:" + userSmsLoginDTO.getPhone(), "captcha");

        if (StringUtils.isEmpty(captcha)) {
            log.error("手机号 {} 的验证码不存在或已过期", userSmsLoginDTO.getPhone());
            throw new CaptchaErrorException(ResultEnum.USER_CAPTCHA_NOT_EXIST);
        }

        // 查询用户
        User loginUser = new LambdaQueryChainWrapper<>(userMapper).eq(User::getPhone, userSmsLoginDTO.getPhone()).one();

        // 未注册则自动注册（兼容原有逻辑，也可引导用户手动注册）
        if (Objects.isNull(loginUser)) {
            loginUser = autoRegisterByPhone(userSmsLoginDTO.getPhone());
        }

        // 校验验证码
        if (!userSmsLoginDTO.getCaptcha().equals(captcha)) {
            log.error("手机号 {} 的验证码错误", userSmsLoginDTO.getPhone());
            throw new CaptchaErrorException(ResultEnum.AUTH_CODE_ERROR);
        }

        // 校验状态
        if (loginUser.getStatus() == 0) {
            throw new AccountForbiddenException(ResultEnum.USER_ACCOUNT_FORBIDDEN);
        }

        // 生成Token
        String token = jwtUtils.generateToken(Map.of("userId", loginUser.getId()), "user");
        Claims claims = jwtUtils.parseToken(token);
        Date expirationDate = claims.getExpiration();
        long expiresIn = (expirationDate.getTime() - System.currentTimeMillis()) / 1000;

        // 删除验证码
        stringRedisTemplate.delete("login:sms:captcha:" + userSmsLoginDTO.getPhone());

        log.info("手机号 {} 用户登录成功", userSmsLoginDTO.getPhone());
        return TokenVO.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .build();
    }

    // ===================== 原有：自动注册（改造适配密码字段） =====================
    private User autoRegisterByPhone(String phone) {
        User user = new User();
        user.setPhone(phone);
        user.setNickname("手机用户_" + phone.substring(phone.length() - 4));
        user.setOpenid("auto_" + System.currentTimeMillis() + "_" + phone.substring(0, 4));
        user.setPassword(PasswordUtil.encode("123456")); // 自动注册默认密码（可引导用户修改）
        user.setStatus(1);

        if (userMapper.insert(user) < 1) {
            log.error("手机号 {} 用户自动注册失败！", phone);
            throw new AccountRegisterFailException(ResultEnum.USER_REGISTER_FAIL);
        }

        log.info("手机号 {} 用户自动注册成功", phone);
        return new LambdaQueryChainWrapper<>(userMapper).eq(User::getPhone, phone).one();
    }

    // ===================== 原有：微信登录（兼容注册逻辑） =====================
    @Override
    public Result loginByWechat(LoginDTO dto) {
        // 1. 校验微信code
        if (StringUtils.isEmpty(dto.getWxCode())) {
            return Result.error("微信授权code不能为空");
        }

        // 2. 获取微信openid
        JSONObject wechatUserInfo = wechatLoginUtil.getWechatUserInfo(dto.getWxCode());
        String openid = wechatUserInfo.getStr("openid");
        String unionid = wechatUserInfo.getStr("unionid");

        // 3. 校验管理员微信
        LambdaQueryWrapper<AdminWechat> awQw = new LambdaQueryWrapper<>();
        awQw.eq(AdminWechat::getOpenid, openid);
        AdminWechat adminWechat = adminWechatMapper.selectOne(awQw);

        if (adminWechat != null) {
            Admin admin = administratorMapper.selectById(adminWechat.getAdminId());
            if (admin == null || admin.getStatus() == 0) {
                return Result.error("管理员账号不存在或已禁用");
            }
            // 生成管理员Token
            String token = jwtUtils.generateToken(Map.of("adminId", admin.getId()), "admin");
            Claims adminClaims = jwtUtils.parseToken(token);
            long adminExpiresIn = (adminClaims.getExpiration().getTime() - System.currentTimeMillis()) / 1000;
            TokenVO adminTokenVO = TokenVO.builder()
                    .token(token)
                    .tokenType("Bearer")
                    .expiresIn(adminExpiresIn)
                    .build();
            return Result.success(adminTokenVO);
        }

        // 4. 校验普通用户微信
        LambdaQueryWrapper<User> userQw = new LambdaQueryWrapper<>();
        userQw.eq(User::getOpenid, openid);
        User user = userMapper.selectOne(userQw);

        if (user != null) {
            if (user.getStatus() == 0) {
                return Result.error("访客账号已禁用");
            }
            // 生成用户Token
            String token = jwtUtils.generateToken(Map.of("userId", user.getId()), "user");
            Claims userClaims = jwtUtils.parseToken(token);
            long userExpiresIn = (userClaims.getExpiration().getTime() - System.currentTimeMillis()) / 1000;
            TokenVO userTokenVO = TokenVO.builder()
                    .token(token)
                    .tokenType("Bearer")
                    .expiresIn(userExpiresIn)
                    .build();
            return Result.success(userTokenVO);
        }

        // 5. 微信快捷注册
        User newUser = new User();
        newUser.setOpenid(openid);
        newUser.setNickname("微信用户_" + openid.substring(0, 8));
        newUser.setAvatar(wechatUserInfo.getStr("avatarUrl"));
        newUser.setPassword(PasswordUtil.encode("123456")); // 默认密码
        newUser.setStatus(1);

        if (userMapper.insert(newUser) < 1) {
            log.error("微信用户注册失败，openid：{}", openid);
            return Result.error("微信登录失败：注册账号失败");
        }

        // 绑定微信关联表
        AdminWechat newAdminWechat = new AdminWechat();
        newAdminWechat.setUserId(newUser.getId());
        newAdminWechat.setOpenid(openid);
        newAdminWechat.setUnionid(unionid);
        adminWechatMapper.insert(newAdminWechat);

        // 生成Token
        String token = jwtUtils.generateToken(Map.of("userId", newUser.getId()), "user");
        Claims newUserClaims = jwtUtils.parseToken(token);
        long newUserExpiresIn = (newUserClaims.getExpiration().getTime() - System.currentTimeMillis()) / 1000;
        TokenVO newUserTokenVO = TokenVO.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(newUserExpiresIn)
                .build();

        log.info("微信用户注册并登录成功，openid：{}", openid);
        return Result.success(newUserTokenVO);
    }

    // ===================== 新增：手机号/邮箱+密码登录（适配注册功能） =====================
    @Override
    public TokenVO loginByAccount(LoginDTO dto) {
        // 1. 校验账号类型
        User loginUser = null;
        if (PHONE_PATTERN.matcher(dto.getUsername()).matches()) {
            loginUser = new LambdaQueryChainWrapper<>(userMapper).eq(User::getPhone, dto.getUsername()).one();
        } else if (EMAIL_PATTERN.matcher(dto.getUsername()).matches()) {
            loginUser = new LambdaQueryChainWrapper<>(userMapper).eq(User::getEmail, dto.getUsername()).one();
        } else {
            throw new BusinessException(ResultEnum.USER_ACCOUNT_FORMAT_ERROR);
        }

        // 2. 校验用户是否存在
        if (Objects.isNull(loginUser)) {
            throw new BusinessException(ResultEnum.USER_NOT_EXIST);
        }

        // 3. 校验密码
        if (!PasswordUtil.matches(dto.getPassword(), loginUser.getPassword())) {
            throw new BusinessException(ResultEnum.USER_PASSWORD_ERROR);
        }

        // 4. 校验状态
        if (loginUser.getStatus() == 0) {
            throw new AccountForbiddenException(ResultEnum.USER_ACCOUNT_FORBIDDEN);
        }

        // 5. 生成Token
        String token = jwtUtils.generateToken(Map.of("userId", loginUser.getId()), "user");
        Claims claims = jwtUtils.parseToken(token);
        Date expirationDate = claims.getExpiration();
        long expiresIn = (expirationDate.getTime() - System.currentTimeMillis()) / 1000;

        log.info("账号 {} 用户登录成功", dto.getUsername());
        return TokenVO.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .build();
    }

    // ===================== 原有：用户分页/增删改查（无修改） =====================
    @Override
    public PageInfo<UserVO, ?> userPage(UserQueryDTO dto) {
        Page<User> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(dto.getStatus() != null, User::getStatus, dto.getStatus())
                .orderByDesc(User::getCreateTime);

        String keywords = dto.getKeywords();
        if (keywords != null && !keywords.trim().isEmpty()) {
            wrapper.and(w -> w
                    .like(User::getOpenid, keywords)
                    .or().like(User::getNickname, keywords)
                    .or().like(User::getPhone, keywords)
                    .or().like(User::getEmail, keywords)
                    .or().like(User::getIntro, keywords)
                    .or().like(User::getLastLoginIp, keywords)
            );
        }

        Page<User> userPage = this.page(page, wrapper);

        List<UserVO> voList = userPage.getRecords().stream().map(this::toVO).collect(Collectors.toList());

        return new PageInfo<>(voList, userPage.getTotal(), dto.getPageNum(), dto.getPageSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addUser(User user) {
        // 新增用户时密码加密
        if (StringUtils.isNotBlank(user.getPassword())) {
            user.setPassword(PasswordUtil.encode(user.getPassword()));
        }
        // 补全openid（避免非空约束）
        if (StringUtils.isBlank(user.getOpenid())) {
            user.setOpenid("sys_" + System.currentTimeMillis());
        }
        return save(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUser(User user) {
        // 修改密码时重新加密
        if (StringUtils.isNotBlank(user.getPassword())) {
            user.setPassword(PasswordUtil.encode(user.getPassword()));
        }
        return updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteUsers(String idsStr) {
        if (idsStr == null || idsStr.trim().isEmpty()) {
            return false;
        }
        List<Long> ids = Arrays.stream(idsStr.split(","))
                .map(String::trim)
                .filter(s -> !s.trim().isEmpty())
                .map(Long::valueOf)
                .collect(Collectors.toList());
        return removeByIds(ids);
    }

    @Override
    public UserVO getUserDetail(Long id) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException(ResultEnum.USER_NOT_EXIST);
        }
        return toVO(user);
    }

    // ===================== 私有方法：User转UserVO =====================
    private UserVO toVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);

        // 性别文字
        vo.setGenderName(switch (user.getGender()) {
            case 1 -> "男";
            case 2 -> "女";
            default -> "未知";
        });

        // 状态文字
        vo.setStatusName(user.getStatus() == 1 ? "正常" : "禁用");

        return vo;
    }

    // ===================== 原有：管理员绑定微信（无修改） =====================
    public Result bindWechat(Long adminId, String wxCode) {
        JSONObject wechatUserInfo = wechatLoginUtil.getWechatUserInfo(wxCode);
        String openid = wechatUserInfo.getStr("openid");
        LambdaQueryWrapper<AdminWechat> qw = new LambdaQueryWrapper<>();
        qw.eq(AdminWechat::getOpenid, openid);
        if (adminWechatMapper.selectCount(qw) > 0) {
            return Result.error("该微信已绑定其他账号");
        }
        AdminWechat adminWechat = new AdminWechat();
        adminWechat.setAdminId(adminId);
        adminWechat.setOpenid(openid);
        adminWechat.setUnionid(wechatUserInfo.getStr("unionid"));
        adminWechatMapper.insert(adminWechat);
        return Result.success("微信绑定成功");
    }

    private String getOpenid(String code) {
        return "wx_openid_" + code;
    }
}