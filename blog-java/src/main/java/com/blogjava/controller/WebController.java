package com.blogjava.controller;

import com.blogjava.common.Result;
import com.blogjava.entity.Account;
import com.blogjava.entity.Admin;
import com.blogjava.entity.User;
import com.blogjava.service.AdminService;
import com.blogjava.service.UserService;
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
  @Resource
  UserService userService;

  @GetMapping("/")
  public Result hello() {
//    int a = 1 / 0;
    HashMap<Object, Object> map = new HashMap<>();
    map.put("name", "hello world");
    return Result.success(map);
  }

  @PostMapping("/login")
  public Result login(@RequestBody Account account) {
    Account dbAccount = null;
    if ("ADMIN".equals(account.getRole())) {
      dbAccount = adminService.login(account);
    } else {
      dbAccount = userService.login(account);
    }

    return Result.success(dbAccount);
  }

  @PostMapping("/register")
  public Result register(@RequestBody User user) {
    userService.register(user);
    return Result.success();
  }

  @PostMapping("/updatePassword")
  public Result updatePassword(@RequestBody Account account) {
//    System.out.println(account);
    if ("ADMIN".equals(account.getRole())) {
      adminService.updatePassword(account);
    }
    if ("USER".equals(account.getRole())) {
      userService.updatePassword(account);
    }
    return Result.success();
  }
}
