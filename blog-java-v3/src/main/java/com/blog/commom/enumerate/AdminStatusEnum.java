package com.blog.commom.enumerate;

import lombok.Getter;

/**
 * 管理员状态枚举
 * 0-禁用 1-正常
 * @author blogpro
 */
@Getter
public enum AdminStatusEnum {

    /** 禁用（无法登录/操作） */
    DISABLE(0, "禁用"),

    /** 正常（可正常使用） */
    NORMAL(1, "正常");

    /** 状态编码（对应数据库admin表的status字段） */
    private final Integer code;

    /** 状态描述 */
    private final String desc;

    AdminStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据编码获取枚举对象
     */
    public static AdminStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (AdminStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 根据编码获取描述
     */
    public static String getDescByCode(Integer code) {
        AdminStatusEnum status = getByCode(code);
        return status != null ? status.getDesc() : "未知状态";
    }

    /**
     * 校验编码是否合法
     */
    public static boolean isValidCode(Integer code) {
        return getByCode(code) != null;
    }
}