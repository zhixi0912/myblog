package com.blogjava.controller;

import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.blogjava.common.Result;
import com.blogjava.entity.Notice;
import com.blogjava.service.NoticeService;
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
@RequestMapping("/notice")
public class NoticeController {

  @Resource
  NoticeService noticeService;

  @PostMapping("/create")
  public Result create(@RequestBody Notice notice) { //@RequestBody 接收前端传来的json参数
    noticeService.create(notice);
    return Result.success();
  }

  @PutMapping("/update")
  public Result update(@RequestBody Notice notice) { //@RequestBody 接收前端传来的json参数
    noticeService.update(notice);
    return Result.success();
  }

  @DeleteMapping("/delete/{id}")
  public Result delete(@PathVariable Integer id) { //@PathVariable 接收前端传来的路径参数
    noticeService.deleteById(id);
    return Result.success();
  }

  @DeleteMapping("/deleteBatch")
  public Result deleteBatch(@RequestBody List<Notice> list) { //@RequestBody 接收前端传来的json参数
    noticeService.deleteBatch(list);
    return Result.success();
  }

  @GetMapping("/selectAll")
  public Result selectAll(){
    List<Notice> noticeList = noticeService.selectAll();
    return Result.success(noticeList);
  }

  /**
   * 分页查询
   */
  @GetMapping("/selectPage")
  public Result selectPage(@RequestParam(defaultValue = "1")  Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize, Notice notice){ /*@RequestParam(required = false) String name*/
    PageInfo<Notice> pageInfo = noticeService.selectPage(pageNum, pageSize, notice);
    return Result.success(pageInfo);
  }
}
