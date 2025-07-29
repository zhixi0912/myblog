package com.blogjava.exception;

import com.blogjava.common.Result;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/*
 * 全局的异常捕获器
 */
@ControllerAdvice("com.blogjava.controller")
public class GlobalExceptionHandler {
  @ExceptionHandler(Exception.class)
  @ResponseBody
  public Result handleException(Exception e){
    return Result.error("系统异常");
  }
}
