package com.blog.commom.exception;

import com.blog.commom.enumerate.ResultEnum;
import lombok.Getter;

/**
 * @author blogpro
 */
@Getter
public class CaptchaErrorException extends RuntimeException {
    private final ResultEnum resultEnum;//返回提示信息枚举(code,message)

    public CaptchaErrorException(ResultEnum resultEnum) {
        this.resultEnum = resultEnum;
    }
}
