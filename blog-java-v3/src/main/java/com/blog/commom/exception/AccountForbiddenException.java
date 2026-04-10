package com.blog.commom.exception;

import com.blog.commom.enumerate.ResultEnum;
import lombok.Getter;

/**
 * @author blogpro
 */
@Getter
public class AccountForbiddenException extends RuntimeException {
    private final ResultEnum resultEnum;

    public AccountForbiddenException(ResultEnum resultEnum) {
        this.resultEnum = resultEnum;
    }
}
