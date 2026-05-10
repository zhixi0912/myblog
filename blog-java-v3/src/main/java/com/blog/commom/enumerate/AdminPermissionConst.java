package com.blog.commom.constant;

/**
 * 管理员权限常量
 * 用于权限校验（如@PreAuthorize、拦截器）
 * @author blogpro
 */
public class AdminPermissionConst {

    // ====================== 模块前缀 ======================
    /** 管理员管理模块前缀 */
    private static final String ADMIN_MODULE = "admin:";

    // ====================== 超级管理员专属权限 ======================
    /** 管理所有管理员（查询/编辑/重置密码/禁用） */
    public static final String ADMIN_MANAGE_ALL = ADMIN_MODULE + "manage:all";

    /** 重置普通管理员密码 */
    public static final String ADMIN_MANAGE_RESET_PWD = ADMIN_MODULE + "manage:reset_pwd";

    /** 编辑/禁用普通管理员 */
    public static final String ADMIN_MANAGE_EDIT = ADMIN_MODULE + "manage:edit";

    /** 查询所有管理员列表 */
    public static final String ADMIN_MANAGE_LIST = ADMIN_MODULE + "manage:list";

    // ====================== 普通管理员自管理权限 ======================
    /** 查看自己的信息 */
    public static final String ADMIN_SELF_VIEW = ADMIN_MODULE + "self:view";

    /** 编辑自己的信息（昵称/头像/手机号等） */
    public static final String ADMIN_SELF_EDIT = ADMIN_MODULE + "self:edit";

    /** 修改自己的密码 */
    public static final String ADMIN_SELF_CHANGE_PWD = ADMIN_MODULE + "self:change_pwd";

    // ====================== 通用权限（所有管理员） ======================
    /** 管理员基础权限（登录后默认拥有） */
    public static final String ADMIN_BASE = ADMIN_MODULE + "base";

    // 私有化构造器，防止实例化
    private AdminPermissionConst() {}
}