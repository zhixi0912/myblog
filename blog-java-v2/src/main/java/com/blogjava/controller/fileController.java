package com.blogjava.controller;

import cn.hutool.core.io.FileUtil;
import com.blogjava.common.Result;
import com.blogjava.exception.CustomerException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 处理文件上传下载相关的接口
 */

@RestController
@RequestMapping("/files")
public class fileController {

  /**
   * 文件上传
   * @param file
   * @return
   */
  @PostMapping("/upload")
  public Result upload(@RequestParam("file") MultipartFile file) throws Exception {
    // 找到文件位置
    String filePath = System.getProperty("user.dir") + "/files/";
    if (!FileUtil.isDirectory(filePath)) {
      FileUtil.mkdir(filePath);
    }
    // 写入文件
    byte[] bytes = file.getBytes();
    String filename = System.currentTimeMillis() + "-" + file.getOriginalFilename();
//    String encodeFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8);
    FileUtil.writeBytes(bytes, filePath + filename);
    String url = "http://localhost:8080/files/download/" + filename;
    return Result.success(url);
  }

  /**
   * 文件下载接口
   * 下载路径：http://localhost:8080/files/download/bg.png
   * @param fileName
   * @param response
   * @throws Exception
   */
  @GetMapping("/download/{fileName}")
  public void download(@PathVariable String fileName, HttpServletResponse response) throws Exception {
    // 找到文件位置
    String filePath = System.getProperty("user.dir") + "/files/";// 获取当前项目的根目录（blog-java的绝对路径 D:\work\workspace\myblog\blog-java）
    String realpath = filePath + fileName; // D:\work\workspace\myblog\blog-java\files\bg.png
    boolean exist = FileUtil.exist(filePath);
    if (!exist) {
      throw new CustomerException("文件不存在");
    }
    // 读取文件的字节流
    byte[] bytes = FileUtil.readBytes(realpath);
    ServletOutputStream os = response.getOutputStream();
    // 输出流对象把文件写出到客户端
    os.write(bytes);
    os.flush();
    os.close();
  }
}
