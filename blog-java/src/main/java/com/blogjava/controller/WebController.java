package com.blogjava.controller;

import com.blogjava.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebController {
  @GetMapping("/hello")
  public Result hello() {
    Result result = new Result();
    result.setCode("200");
    result.setMessage("hello");
    result.setData("Hello World");
    return result;
  }
}
