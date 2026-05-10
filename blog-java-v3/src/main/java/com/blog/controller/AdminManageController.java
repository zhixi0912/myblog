package com.blog.controller;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.blog.commom.enumerate.AdminTypeEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.AdminCreateDTO;
import com.blog.commom.model.dto.AdminEditDTO;
import com.blog.commom.model.dto.AdminPasswordResetDTO;
import com.blog.commom.model.dto.AdminQueryDTO;
import com.blog.commom.model.vo.AdminVO;
import com.blog.commom.result.Result;
import com.blog.commom.util.AdminPermissionUtil;
import com.blog.commom.util.JwtUtils;
import com.blog.service.AdminManageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotEmpty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 管理员表 前端控制器
 * </p>
 *
 * @author 知兮
 * @since 2024-03-07
 */
@RestController
@RequestMapping("/adminManage")
@Tag(name = "管理员信息管理")
@CrossOrigin
@Slf4j
public class AdminManageController {
    @Autowired
    private AdminPermissionUtil adminPermissionUtil;

    private final AdminManageService adminManageService;
    private final JwtUtils jwtUtils;

    @Autowired
    public AdminManageController(AdminManageService adminManageService, JwtUtils jwtUtils) {
        this.adminManageService = adminManageService;
        this.jwtUtils = jwtUtils;
    }

    // ====================== 超级管理员专属接口 ======================
    @GetMapping("/list")
    @Operation(summary = "查询所有管理员列表（仅超级管理员）")
    public Result<PageInfo<AdminVO, ?>> listAdmin(AdminQueryDTO queryDTO, HttpServletRequest request) {
        try {
            // 统一校验超级管理员权限
            adminPermissionUtil.checkSuperAdmin(request);
            // 执行列表查询
            PageInfo<AdminVO, ?> result = adminManageService.listAdmin(queryDTO);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("查询管理员列表异常", e);
            return Result.error(500, "系统内部错误");
        }
    }

    /**
     * 重置普通管理员密码（仅超级管理员）
     */
    @GetMapping("/resetPassword/{adminId}")
    @Operation(summary = "重置普通管理员密码（仅超级管理员）")
    public Result<?> resetAdminPassword(
            @PathVariable Long adminId, // 从 URL 路径获取 ID
            HttpServletRequest request) {
        try {
            // 1. 校验当前登录者是超级管理员
            Long superAdminId = adminPermissionUtil.checkSuperAdmin(request);
            // 2. 校验被重置密码的管理员是普通管理员
            adminPermissionUtil.checkNormalAdmin(adminId);
            // 3. 执行密码重置逻辑（不再传 newPassword）
            adminManageService.resetAdminPassword(adminId, superAdminId);
            return Result.success("密码重置成功，初始密码为 123456");
        } catch (BusinessException e) {
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("重置管理员密码异常", e);
            return Result.error(500, "系统内部错误");
        }
    }

    /**
     * 新增普通管理员（仅超级管理员）
     */
    @PostMapping("/add")
    @Operation(summary = "新增普通管理员（仅超级管理员）")
    public Result<?> addAdmin(@RequestBody @Validated AdminCreateDTO dto,
                              HttpServletRequest request) {
        try {
            // 1. 校验当前登录者是超级管理员
            Long superAdminId = adminPermissionUtil.checkSuperAdmin(request);
            // 2. 执行创建逻辑
            adminManageService.addAdmin(dto, superAdminId);
            return Result.success("创建成功");
        } catch (BusinessException e) {
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("新增管理员异常", e);
            return Result.error(500, "系统内部错误");
        }
    }

    @PostMapping("/edit")
    @Operation(summary = "编辑普通管理员信息（仅超级管理员）")
//    @PreAuthorize("hasAuthority('admin:manage')")
    public Result<?> editAdmin(@RequestBody @Validated AdminEditDTO dto, HttpServletRequest request) {
        try {
            // 一键校验超级管理员权限
            adminPermissionUtil.checkSuperAdmin(request);
            // 校验被编辑对象不是超级管理员
            adminPermissionUtil.checkNormalAdmin(dto.getId());

            // 执行编辑逻辑
            adminManageService.editAdminBySuper(dto);
            return Result.success("编辑成功");
        } catch (BusinessException e) {
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("编辑管理员异常", e);
            return Result.error(500, "系统内部错误");
        }
    }

    /**
     * 删除普通管理员（仅超级管理员，支持批量）
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除普通管理员（仅超级管理员，支持批量）")
    public Result<?> deleteAdmins(
            @RequestBody @NotEmpty(message = "管理员ID不能为空") String ids, // ✅ 接收 Body 中的纯字符串
            HttpServletRequest request) {
        try {
            // 1. 校验当前登录者是超级管理员
            Long superAdminId = adminPermissionUtil.checkSuperAdmin(request);

            // 2. 将逗号分隔的字符串转换为 Long 列表
            List<Long> adminIdList = Arrays.stream(ids.split(","))
                    .map(String::trim)
                    .filter(StringUtils::isNotBlank)
                    .map(Long::valueOf)
                    .collect(Collectors.toList());

            // 3. 执行批量删除逻辑
            adminManageService.deleteAdmins(adminIdList);
            return Result.success("删除成功");
        } catch (NumberFormatException e) {
            return Result.error("ID格式错误，必须是数字，多个用逗号分隔");
        } catch (BusinessException e) {
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("删除管理员异常", e);
            return Result.error(500, "系统内部错误");
        }
    }

    // ====================== 普通管理员自管理接口 ======================
    @GetMapping("/self/info")
    @Operation(summary = "查看自己的信息（所有管理员）/查看指定管理员信息（仅超级管理员）")
    public Result<?> getSelfInfo(
            @RequestParam(required = false) Long adminId,
            HttpServletRequest request) {
        try {
            Long targetAdminId;

            if (adminId != null) {
                Long currentAdminId = getCurrentAdminId(request);
                AdminVO currentAdmin = adminManageService.getAdminById(currentAdminId);

                // 权限校验：普通管理员只能查自己
                if (!AdminTypeEnum.SUPER_ADMIN.getCode().equals(currentAdmin.getAdminType())
                        && !adminId.equals(currentAdminId)) {
                    return Result.error("无权限查看他人信息");
                }

                targetAdminId = adminId;
            } else {
                // 无参数，查自己
                targetAdminId = getCurrentAdminId(request);
            }

            return Result.success(adminManageService.getAdminById(targetAdminId));
        } catch (BusinessException e) {
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("查询管理员信息异常", e);
            return Result.error(500, "系统内部错误");
        }
    }

    @PostMapping("/self/edit")
    @Operation(summary = "编辑自己的信息（所有管理员）")
//    @PreAuthorize("hasAuthority('admin:self')")
    public Result<?> editSelfInfo(@RequestBody AdminEditDTO dto, HttpServletRequest request) {
        Long adminId = getCurrentAdminId(request);
        // 校验：只能编辑自己的信息
        if (!dto.getId().equals(adminId)) {
            return Result.error("仅可编辑自己的信息");
        }
        adminManageService.editSelfInfo(dto);
        return Result.success("编辑成功");
    }

    @PostMapping("/self/updatePassword")
    @Operation(summary = "修改自己的密码（所有管理员）")
    public Result<?> changeSelfPassword(@RequestBody @Validated(AdminPasswordResetDTO.SelfReset.class) AdminPasswordResetDTO dto, HttpServletRequest request) {
        Long adminId = getCurrentAdminId(request);
        adminManageService.changeSelfPassword(adminId, dto.getOldPassword(), dto.getNewPassword());
        return Result.success("密码修改成功");
    }

    // 工具方法：从Token获取当前登录管理员ID
    private Long getCurrentAdminId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring("Bearer ".length());
        return jwtUtils.parseToken(token).get("adminId", Long.class);
    }
}
