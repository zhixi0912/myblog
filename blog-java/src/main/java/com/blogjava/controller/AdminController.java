package com.blogjava.controller;

import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.blogjava.common.Result;
import com.blogjava.entity.Admin;
import com.blogjava.service.AdminService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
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

  @DeleteMapping("/deleteBatch")
  public Result deleteBatch(@RequestBody List<Admin> list) { //@RequestBody 接收前端传来的json参数
    adminService.deleteBatch(list);
    return Result.success();
  }

  @GetMapping("/selectAll")
  public Result selectAll(){
    List<Admin> adminList = adminService.selectAll();
    return Result.success(adminList);
  }

  /**
   * 批量导出
   */
  @GetMapping("/export")
  public void export(HttpServletResponse response) throws Exception {
//    1,拿到所有数据
    List<Admin> list = adminService.selectAll();
//    2,构建Writer对象
    ExcelWriter writer = ExcelUtil.getWriter(true);
//    3,设置中文表头
    writer.addHeaderAlias("username", "用户名");
    writer.addHeaderAlias("nickname", "昵称");
    writer.addHeaderAlias("avatar_url", "用户头像");
    writer.addHeaderAlias("tel", "电话");
    writer.addHeaderAlias("email", "邮箱");
    writer.addHeaderAlias("status", "状态");
    writer.addHeaderAlias("创建时间", "create_time");

    //默认的未添加alias的属性也会写出，如果想只写出加了别名的字段，可以调用此方法排除之
    writer.setOnlyAlias(true);
//    4,写出数据到Writer

    writer.write(list);
//    5,设置输出的文件的名称以及输出流的头信息
    response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
    String flieName = URLEncoder.encode("管理员信息", StandardCharsets.UTF_8);
    response.setHeader("Content-Disposition", "attachment; filename=" + flieName + ".xlsx");
//    写出到输出流，并关闭writer
    ServletOutputStream os = response.getOutputStream();
    writer.flush(os);
    writer.close();
    os.close();
  }


  @PostMapping("/import")
  public Result importExcel(@RequestParam("file") MultipartFile file) throws Exception {
    // 1,拿到输入流构建reader
    InputStream inputStream = file.getInputStream();
    ExcelReader reader = ExcelUtil.getReader(inputStream);
    // 2,通过Reader读取excel里边的数据
    reader.addHeaderAlias("用户名", "username");
    reader.addHeaderAlias("昵称", "nickname");
    reader.addHeaderAlias("用户头像", "avatar_url");
    reader.addHeaderAlias("电话", "tel");
    reader.addHeaderAlias("邮箱", "email");
    reader.addHeaderAlias("状态", "status");
    reader.addHeaderAlias("创建时间", "create_time");

    List<Admin> list = reader.readAll(Admin.class);
    // 3,将数据写到数据库
    for (Admin admin : list) {
      adminService.create(admin);
    }
    return Result.success();
  }

  /**
   * 分页查询
   */
  @GetMapping("/selectPage")
  public Result selectPage(@RequestParam(defaultValue = "1")  Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize, Admin admin){ /*@RequestParam(required = false) String name*/
    PageInfo<Admin> pageInfo = adminService.selectPage(pageNum, pageSize, admin);
    return Result.success(pageInfo);
  }
}
