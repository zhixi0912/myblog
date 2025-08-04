package com.blogjava.controller;

import com.blogjava.common.Result;
import com.blogjava.entity.Admin;
import com.blogjava.mapper.AdminMapper;
import com.blogjava.service.AdminService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;

@RestController
public class WebController {

  @Resource
  AdminService adminService;

  @GetMapping("/")
  public Result hello() {
//    int a = 1 / 0;
    HashMap<Object, Object> map = new HashMap<>();
    map.put("name", "hello world");
    return Result.success(map);
  }

  @PostMapping("/login")
  public Result login(@RequestBody Admin admin) {
    Admin dbAdmin = adminService.login(admin);
    return Result.success(dbAdmin);
  }

}
