package com.blogjava.controller;

import com.blogjava.common.Result;
import com.blogjava.service.AdminService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;

@RestController
public class WebController {

  @Resource
  AdminService adminService;

  @GetMapping("/hello")
  public Result hello() {
    int a = 1 / 0;
    HashMap<Object, Object> map = new HashMap<>();
    map.put("name", "hello world");
    return Result.success(map);
  }

  @GetMapping("/admin")
  public Result admin(String name) {
  String admin = adminService.admin(name);
    return Result.success(admin);
  }
}
