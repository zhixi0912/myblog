package com.blogjava.controller;

import com.blogjava.common.Result;
import com.blogjava.entity.Admin;
import com.blogjava.service.AdminService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

  @Resource
  AdminService adminService;

  @PostMapping("/create")
  public Result create(@RequestBody Admin admin) { //@RequestBody 接收前端传来的json参数
    adminService.create(admin);
    return Result.success();
  }

  @PutMapping("/update")
  public Result update(@RequestBody Admin admin) { //@RequestBody 接收前端传来的json参数
    adminService.update(admin);
    return Result.success();
  }

  @DeleteMapping("/delete/{id}")
  public Result delete(@PathVariable Integer id) { //@PathVariable 接收前端传来的路径参数
    adminService.deleteById(id);
    return Result.success();
  }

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
