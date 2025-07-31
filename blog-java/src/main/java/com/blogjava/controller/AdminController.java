package com.blogjava.controller;

import com.blogjava.common.Result;
import com.blogjava.entity.Admin;
import com.blogjava.service.AdminService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

  /**
   * 分布查询
   *
   */
  @GetMapping("/selectPage")
  public Result selectPage(@RequestParam(defaultValue = "1")  Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize, Admin admin){ /*@RequestParam(required = false) String name*/
    PageInfo<Admin> pageInfo = adminService.selectPage(pageNum, pageSize, admin);
    return Result.success(pageInfo);
  }
}
