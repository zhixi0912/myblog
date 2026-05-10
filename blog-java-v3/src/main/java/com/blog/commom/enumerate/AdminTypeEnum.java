package com.blog.commom.enumerate;

import lombok.Getter;

/**
 * 管理员类型枚举
 * 1-超级管理员 2-普通管理员
 * @author blogpro
 */
@Getter // 自动生成getter方法
public enum AdminTypeEnum {

    /** 超级管理员（最高权限） */
    SUPER_ADMIN(1, "超级管理员"),

    /** 普通管理员（受限权限） */
    NORMAL_ADMIN(2, "普通管理员");

    /** 类型编码（对应数据库admin表的admin_type字段） */
    private final Integer code;

    /** 类型描述（用于前端展示/日志说明） */
    private final String desc;

    // 构造器（私有化，仅枚举内部使用）
    AdminTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据编码获取枚举对象（常用工具方法）
     * @param code 类型编码（1/2）
     * @return 对应的枚举对象，无匹配则返回null
     */
    public static AdminTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (AdminTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 根据编码获取描述（用于VO转换/前端展示）
     * @param code 类型编码（1/2）
     * @return 类型描述，无匹配则返回"未知类型"
     */
    public static String getDescByCode(Integer code) {
        AdminTypeEnum type = getByCode(code);
        return type != null ? type.getDesc() : "未知类型";
    }

    /**
     * 校验编码是否合法（用于参数校验）
     * @param code 类型编码
     * @return true=合法，false=非法
     */
    public static boolean isValidCode(Integer code) {
        return getByCode(code) != null;
    }
}