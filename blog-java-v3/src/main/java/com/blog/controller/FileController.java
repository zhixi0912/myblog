package com.blog.controller;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.model.dto.FileInfoDTO;
import com.blog.commom.result.Result;
import com.blog.service.IFileService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 文件管理控制器（适配全局Result返回）
 */
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "文件管理接口")
public class FileController {

    private final IFileService fileService;

    /**
     * 上传文件（适配前端FormData上传）
     */
    @PostMapping
    @Operation(summary = "文件上传", description = "接收FormData格式文件，返回文件信息")
    public Result<FileInfoDTO> upload(@RequestParam("file") MultipartFile file) {
        FileInfoDTO fileInfo = fileService.upload(file);
        return Result.success(fileInfo);
    }

    /**
     * 删除文件（适配前端delete接口）
     */
    @DeleteMapping
    @Operation(summary = "文件删除", description = "根据文件路径删除OSS文件")
    public Result<String> delete(@RequestParam("filePath") String filePath) {
        fileService.delete(filePath);
        return Result.success("文件删除成功");
    }

    /**
     * 下载文件（返回文件流，特殊处理）
     */
    @GetMapping
    @Operation(summary = "文件下载", description = "根据URL下载文件")
    public ResponseEntity<byte[]> download(@RequestParam("url") String url) {
        try {
            // 1. 调用服务获取文件流
            InputStream inputStream = fileService.download(url);
            byte[] bytes = inputStream.readAllBytes();
            inputStream.close();

            // 2. 构建下载响应头
            HttpHeaders headers = new HttpHeaders();
            String fileName = url.substring(url.lastIndexOf("/") + 1);
            // 解决中文文件名乱码
            headers.setContentDispositionFormData("attachment",
                    URLEncoder.encode(fileName, StandardCharsets.UTF_8));
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            // 3. 返回文件流（无需包装Result，因为是二进制流）
            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            // 异常时返回错误信息（二进制流形式）
            byte[] errorBytes = Result.error(ResultEnum.FILE_DOWNLOAD_FAIL, e.getMessage())
                    .toString().getBytes(StandardCharsets.UTF_8);
            return new ResponseEntity<>(errorBytes, HttpStatus.BAD_REQUEST);
        }
    }
}
