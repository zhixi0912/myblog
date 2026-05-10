package com.blog.commom.exception;

import com.blog.commom.enumerate.ResultEnum;
import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    /**
     * 异常状态码
     */
    private final Integer code;

    /**
     * 错误信息
     */
    private final String message;

    // ===================== 常用构造方法（完整兼容你现在的代码）=====================

    /**
     * 直接传入错误信息（默认业务异常码）
     */
    public BusinessException(String message) {
        super(message);
        this.code = ResultEnum.BUSINESS_ERROR.getCode();
        this.message = message;
    }

    /**
     * 传入状态码 + 错误信息
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    /**
     * 传入枚举（推荐）
     */
    public BusinessException(ResultEnum resultEnum) {
        super(resultEnum.getMessage());
        this.code = resultEnum.getCode();
        this.message = resultEnum.getMessage();
    }

    /**
     * 传入枚举 + 自定义信息
     */
    public BusinessException(ResultEnum resultEnum, String message) {
        super(message);
        this.code = resultEnum.getCode();
        this.message = message;
    }
}