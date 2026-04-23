package com.blog.service;

import com.blog.commom.model.dto.FileInfoDTO;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * 文件服务接口
 */
public interface IFileService {

    /**
     * 上传文件到阿里云OSS
     * @param file 上传的文件
     * @return 文件信息DTO
     */
    FileInfoDTO upload(MultipartFile file);

    /**
     * 从OSS删除文件
     * @param filePath 文件路径（URL或OSS相对路径）
     */
    void delete(String filePath);

    /**
     * 从OSS下载文件
     * @param filePath 文件路径（URL或OSS相对路径）
     * @return 文件输入流
     */
    InputStream download(String filePath);
}
