package com.blog.commom.enumerate;

import lombok.Getter;

/**
 * @author blogpro
 */
@Getter
public enum ResultEnum {

    /* 成功状态码 */
    SUCCESS(1, "操作成功！"),

    /* 错误状态码 */
    FAIL(0, "操作失败！"),

    /* 参数错误：10001-19999 */
    PARAM_IS_INVALID(10001, "参数无效"),
    PARAM_IS_BLANK(10002, "参数为空"),
    PARAM_TYPE_BIND_ERROR(10003, "参数格式错误"),
    PARAM_NOT_COMPLETE(10004, "参数缺失"),

    /* 用户错误：20001-29999*/
    USER_NOT_LOGGED_IN(20001, "用户未登录，请先登录"),
    USER_PASSWORD_ERROR(20002, "密码错误"),
    USER_ACCOUNT_FORBIDDEN(20003, "账号已被禁用"),
    USER_NOT_EXIST(20004, "用户不存在"),
    USER_HAS_EXISTED(20005, "用户已存在"),
    USER_CAPTCHA_ERROR(20006, "验证码错误"),
    USER_CAPTCHA_NOT_EXIST(20007, "验证码不存在或已过期"),
    USER_REGISTER_FAIL(20007, "用户注册失败"),

    /* 系统错误：40001-49999 */
    FILE_MAX_SIZE_OVERFLOW(40003, "上传尺寸过大"),
    FILE_ACCEPT_NOT_SUPPORT(40004, "上传文件格式不支持"),
    ACCESS_LIMIT_REACHED(40005, "访问频率超过限制"),
    FILE_EMPTY(40006, "上传文件不能为空"),
    FILE_UPLOAD_FAIL(40007, "文件上传失败"),
    FILE_DELETE_FAIL(40008, "文件删除失败"),
    FILE_DOWNLOAD_FAIL(40009, "文件下载失败"),

    /* 数据错误：50001-599999 */
    RESULT_DATA_NONE(50001, "数据未找到"),
    DATA_IS_WRONG(50002, "数据有误"),
    DATA_ALREADY_EXISTED(50003, "数据已存在"),
    AUTH_CODE_ERROR(50004, "验证码错误"),
    // 新增通用业务错误码
    BUSINESS_ERROR(50005, "业务操作失败"),
    ADMIN_NOT_FOUND(50006, "管理员不存在"),
    CANNOT_RESET_SUPER_ADMIN(50007, "不可重置超级管理员密码"),
    OLD_PASSWORD_ERROR(50008, "原密码错误"),
    CANNOT_EDIT_SUPER_ADMIN(50009, "禁止编辑超级管理员信息"),
    /* 权限错误：70001-79999 */
    PERMISSION_UNAUTHENTICATED(70001, "此操作需要登陆系统！"),

    PERMISSION_UNAUTHORIZED(70002, "权限不足，无权操作！"),

    PERMISSION_EXPIRE(70003, "登录状态过期！"),

    PERMISSION_TOKEN_EXPIRED(70004, "token已过期"),

    PERMISSION_LIMIT(70005, "访问次数受限制"),

    PERMISSION_TOKEN_INVALID(70006, "无效token"),

    PERMISSION_SIGNATURE_ERROR(70007, "签名失败"),


    USER_PHONE_EXIST(80001, "手机号已注册"),
    USER_EMAIL_EXIST(80002, "邮箱已注册"),
    USER_ACCOUNT_FORMAT_ERROR(80003, "账号格式错误（请输入手机号/邮箱）"),
    USER_OPENID_EXIST(80004, "该微信已绑定其他账号");
    // 状态码
    int code;
    // 提示信息
    String message;

    ResultEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int code() {
        return code;
    }

    public String message() {
        return message;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}