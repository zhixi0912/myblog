package com.blog.controller;

import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.UserQueryDTO;
import com.blog.commom.model.vo.UserVO;
import com.blog.commom.result.Result;
import com.blog.commom.util.AdminPermissionUtil;
import com.blog.entity.User;
import com.blog.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/user")
@Tag(name = "访客用户管理模块", description = "所有管理员都可以操作")
@Slf4j
public class UserController {

    private final UserService userService;
    private final AdminPermissionUtil permissionUtil;

    public UserController(UserService userService, AdminPermissionUtil permissionUtil) {
        this.userService = userService;
        this.permissionUtil = permissionUtil;
    }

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