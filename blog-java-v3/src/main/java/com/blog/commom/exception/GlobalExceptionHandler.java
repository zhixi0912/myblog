package com.blog.commom.exception;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.result.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public Result<?> businessException(BusinessException e) {
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * JSON 解析/参数格式错误
     */
    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public Result<?> jsonError(Exception e) {
        return Result.error(ResultEnum.PARAM_IS_INVALID.getCode(), "参数格式错误，请检查ID或数字类型");
    }

    /**
     * 兜底错误
     */
    @ExceptionHandler(Exception.class)
    public Result<?> defaultError(Exception e) {
        e.printStackTrace();
        return Result.error(ResultEnum.PARAM_TYPE_BIND_ERROR.getCode(), "服务器异常：" + e.getMessage());
    }
}