package com.blogjava.controller;

import com.blogjava.common.Result;
import com.blogjava.entity.Admin;
import com.blogjava.service.AdminService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

  @Resource
  AdminService adminService;

  @GetMapping("/selectAll")
  public Result selectAll(){
    List<Admin> adminList = adminService.selectAll();
    return Result.success(adminList);
  }

}
