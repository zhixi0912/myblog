package com.blog.commom.exception;

import com.blog.commom.enumerate.ResultEnum;
import lombok.Getter;

/**
 * 通用业务异常（替代零散的业务报错，统一异常体系）
 * @author blogpro
 */
@Getter
public class BusinessException extends RuntimeException {
    /** 异常状态码（复用ResultEnum枚举） */
    private final Integer code;
    private String message;
    /**
     * 仅传错误信息（默认使用通用业务错误码）
     */
    public BusinessException(String message) {
        super(message);
        this.code = ResultEnum.BUSINESS_ERROR.getCode(); // 需在ResultEnum中补充该枚举值
    }

    /**
     * 传状态码+错误信息（适配不同业务场景）
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 传ResultEnum枚举（推荐，标准化状态码）
     */
    public BusinessException(ResultEnum resultEnum) {
        super(resultEnum.getMessage());
        this.code = resultEnum.getCode();
        this.message = resultEnum.getMessage();
    }

    public BusinessException(ResultEnum resultEnum, String message) {
        super(message);
        this.code = resultEnum.getCode();
        this.message = message;
    }


}
