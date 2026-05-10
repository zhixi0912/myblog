package com.blog.commom.exception;

import com.blog.commom.enumerate.ResultEnum;
import lombok.Getter;

/**
 * @author blogpro
 */
@Getter
public class AccountRegisterFailException extends RuntimeException {
    private final ResultEnum resultEnum;//返回提示信息枚举(code,message)

    public AccountRegisterFailException(ResultEnum resultEnum) {
        this.resultEnum = resultEnum;
    }
}
