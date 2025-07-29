package com.blogjava.exception;

import com.blogjava.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/*
 * 全局的异常捕获器
 */
@ControllerAdvice("com.blogjava.controller")
public class GlobalExceptionHandler {
  private  static  final Logger logs = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(Exception.class)
  @ResponseBody
  public Result error(Exception e){
    logs.error("系统异常！", e);
    return Result.error("系统异常");
  }

  @ExceptionHandler(CustomerException.class)
  @ResponseBody
  public Result customerError(CustomerException e){
    logs.error("自定义错误！", e);
    return Result.error(e.getCode(), e.getMessage());
  }
}
