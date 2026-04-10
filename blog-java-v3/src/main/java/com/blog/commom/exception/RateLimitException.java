package com.blog.commom.exception;

import com.blog.commom.enumerate.ResultEnum;
import lombok.Getter;

/**
 * @author blogpro
 */
@Getter
public class RateLimitException extends RuntimeException{
    private final ResultEnum resultEnum;

    public RateLimitException(ResultEnum resultEnum) {
        this.resultEnum = resultEnum;
    }
}
