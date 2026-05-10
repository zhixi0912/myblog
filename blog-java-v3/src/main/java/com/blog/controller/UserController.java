package com.blog.controller;

import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.UserQueryDTO;
import com.blog.commom.model.vo.AdminVO;
import com.blog.commom.model.vo.UserVO;
import com.blog.commom.result.Result;
import com.blog.commom.util.AdminPermissionUtil;
import com.blog.commom.util.JwtUtils;
import com.blog.entity.Admin;
import com.blog.entity.User;
import com.blog.mapper.AdministratorMapper;
import com.blog.mapper.UserMapper;
import com.blog.service.UserService;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@Tag(name = "访客用户管理模块", description = "所有管理员都可以操作")
@Slf4j
public class UserController {

    private final UserService userService;
    private final AdminPermissionUtil permissionUtil;

    // 自动注入
    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AdministratorMapper administratorMapper;

    @Autowired
    private UserMapper userMapper;

    public UserController(UserService userService, AdminPermissionUtil permissionUtil) {
        this.userService = userService;
        this.permissionUtil = permissionUtil;
    }

    // ======================== 【新增】获取当前登录用户信息（管理员/访客通用） ========================
    @GetMapping("/info")
    @Operation(summary = "获取当前登录用户信息（自动识别管理员/访客）")
    public Result getUserInfo(HttpServletRequest request) {
        // 1. 获取Token
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return Result.error("未登录");
        }
        String token = authorization.substring("Bearer ".length());

        // 2. 解析Token
        Claims claims = jwtUtils.parseToken(token);
        String subject = claims.getSubject();

        // 3. 管理员
        if ("admin".equals(subject)) {
            Long adminId = claims.get("adminId", Long.class);
            Admin admin = administratorMapper.selectById(adminId);
            if (admin == null) {
                return Result.error("管理员不存在");
            }
            AdminVO adminVO = new AdminVO();
            BeanUtils.copyProperties(admin, adminVO);
            return Result.success(adminVO);
        }

        // 4. 普通访客
        else if ("user".equals(subject)) {
            Long userId = claims.get("userId", Long.class);
            User user = userMapper.selectById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            UserVO userVO = new UserVO();
            BeanUtils.copyProperties(user, userVO);

            // 填充性别、状态文字
            userVO.setGenderName(switch (user.getGender()) {
                case 1 -> "男";
                case 2 -> "女";
                default -> "未知";
            });
            userVO.setStatusName(user.getStatus() == 1 ? "正常" : "禁用");

            return Result.success(userVO);
        }

        return Result.error("用户类型错误");
    }

    // ======================== 原有接口不动 ========================
    @GetMapping("/list")
    @Operation(summary = "访客分页列表（keywords模糊全字段）")
    public Result<PageInfo<UserVO, ?>> list(UserQueryDTO dto) {
        return Result.success(userService.userPage(dto));
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "查询访客用户详情（根据ID）")
    public Result<UserVO> getUserDetail(@PathVariable Long id) {
        return Result.success(userService.getUserDetail(id));
    }

    @PostMapping("/add")
    @Operation(summary = "新增访客")
    public Result<?> add(@RequestBody User user, HttpServletRequest request) {
        permissionUtil.checkLogin(request);
        userService.addUser(user);
        return Result.success("新增成功");
    }

    @PostMapping("/update")
    @Operation(summary = "修改访客")
    public Result<?> update(@RequestBody User user, HttpServletRequest request) {
        permissionUtil.checkLogin(request);
        userService.updateUser(user);
        return Result.success("修改成功");
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除访客，支持逗号字符串：1,2,3")
    public Result<?> delete(@RequestBody String ids, HttpServletRequest request) {
        permissionUtil.checkSuperAdmin(request);
        userService.deleteUsers(ids);
        return Result.success("删除成功");
    }
}