package com.blog.service.impl;

import com.blog.commom.enumerate.ResultEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.dto.FileInfoDTO;
import com.blog.commom.util.AliOssUtil;
import com.blog.service.IFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

/**
 * 文件服务实现类
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FileServiceImpl implements IFileService {

    private final AliOssUtil aliOssUtil;

    /**
     * 上传文件
     */
    @Override
    public FileInfoDTO upload(MultipartFile file) {
        // 1. 校验文件非空
        if (file == null || file.isEmpty()) {
            log.error("文件上传失败：文件为空");
            throw new BusinessException(ResultEnum.FILE_EMPTY);
        }

        try {
            // 2. 生成唯一文件名（避免重复）
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !originalFilename.contains(".")) {
                throw new BusinessException(ResultEnum.PARAM_IS_INVALID, "文件格式无效，无后缀名");
            }
            String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            String objectName = UUID.randomUUID().toString() + suffix;

            // 3. 调用OSS工具类上传
            byte[] fileBytes = file.getBytes();
            String fileUrl = aliOssUtil.upload(fileBytes, objectName);

            // 4. 封装返回结果
            FileInfoDTO fileInfo = new FileInfoDTO();
            fileInfo.setName(objectName);
            fileInfo.setUrl(fileUrl);
            fileInfo.setSize(file.getSize());
            fileInfo.setType(file.getContentType());

            log.info("文件上传成功：{}，URL：{}", objectName, fileUrl);
            return fileInfo;
        } catch (IOException e) {
            log.error("文件上传失败：读取文件异常", e);
            throw new BusinessException(ResultEnum.FILE_UPLOAD_FAIL, "读取文件失败：" + e.getMessage());
        } catch (Exception e) {
            log.error("文件上传失败：OSS操作异常", e);
            throw new BusinessException(ResultEnum.FILE_UPLOAD_FAIL, e.getMessage());
        }
    }

    /**
     * 删除文件
     */
    @Override
    public void delete(String filePath) {
        // 1. 校验路径非空
        if (filePath == null || filePath.trim().isEmpty()) {
            log.error("文件删除失败：文件路径为空");
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID, "文件路径不能为空");
        }

        try {
            aliOssUtil.delete(filePath);
            log.info("文件删除成功：{}", filePath);
        } catch (Exception e) {
            log.error("文件删除失败：{}", filePath, e);
            throw new BusinessException(ResultEnum.FILE_DELETE_FAIL, e.getMessage());
        }
    }

    /**
     * 下载文件
     */
    @Override
    public InputStream download(String filePath) {
        // 1. 校验路径非空
        if (filePath == null || filePath.trim().isEmpty()) {
            log.error("文件下载失败：文件路径为空");
            throw new BusinessException(ResultEnum.PARAM_IS_INVALID, "文件路径不能为空");
        }

        try {
            InputStream inputStream = aliOssUtil.download(filePath);
            log.info("文件下载成功：{}", filePath);
            return inputStream;
        } catch (Exception e) {
            log.error("文件下载失败：{}", filePath, e);
            throw new BusinessException(ResultEnum.FILE_DOWNLOAD_FAIL, e.getMessage());
        }
    }
}
