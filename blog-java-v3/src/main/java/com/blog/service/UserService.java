package com.blog.service;

import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.LoginDTO;
import com.blog.commom.model.dto.UserQueryDTO;
import com.blog.commom.model.dto.UserRegisterDTO;
import com.blog.commom.model.dto.UserSmsLoginDTO;
import com.blog.commom.model.vo.TokenVO;
import com.blog.commom.model.vo.UserLoginVO;
import com.blog.commom.model.vo.UserVO;
import com.blog.commom.result.Result;
import com.blog.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 用户表 服务类
 * </p>
 *
 * @author 知兮
 * @since 2024-02-03
 */
public interface UserService extends IService<User> {


    /**
     *
     * @param userSmsLoginDTO 用户手机号登录表单
     * @return 用户信息返回
     */
    TokenVO smsLogin(UserSmsLoginDTO userSmsLoginDTO);


    Result loginByWechat(LoginDTO dto);
    PageInfo<UserVO, ?> userPage(UserQueryDTO dto);
    boolean addUser(User user);
    boolean updateUser(User user);
    boolean deleteUsers(String idsStr);

    UserVO getUserDetail(Long id);

    // 新增：手机号/邮箱+密码登录方法
    TokenVO loginByAccount(LoginDTO dto);

    // 新增：用户注册方法（如果还没加）
    Result register(UserRegisterDTO dto);
}
