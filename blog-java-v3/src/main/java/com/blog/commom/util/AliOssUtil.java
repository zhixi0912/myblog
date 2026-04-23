package com.blog.commom.util;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import com.blog.commom.model.dto.OssConfigDTO;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * 阿里云OSS工具类（修复构造函数+移除无效注解）
 */
@Slf4j
public class AliOssUtil {

    // OSS配置（非final，避免构造函数初始化冲突）
    private final OssConfigDTO ossConfig;
    // OSS客户端（按需初始化）
    private OSS ossClient;

    // ========== 核心：保留单参构造函数（接收OssConfigDTO） ==========
    public AliOssUtil(OssConfigDTO ossConfig) {
        this.ossConfig = ossConfig;
    }

    /**
     * 初始化OSS客户端
     */
    private void initOssClient() {
        if (this.ossClient == null) {
            this.ossClient = new OSSClientBuilder().build(
                    ossConfig.getEndpoint(),
                    ossConfig.getAccessKeyId(),
                    ossConfig.getAccessKeySecret()
            );
        }
    }

    /**
     * 上传文件到OSS
     * @param bytes 文件字节数组
     * @param objectName OSS存储名称
     * @return 文件访问URL
     */
    public String upload(byte[] bytes, String objectName) {
        initOssClient();
        try {
            // 上传到avatar目录下
            String fullObjectName = "avatar/" + objectName;
            ossClient.putObject(ossConfig.getBucketName(), fullObjectName, new ByteArrayInputStream(bytes));
            // 构建访问URL（确保url末尾有/，避免拼接错误）
            String baseUrl = ossConfig.getUrl().endsWith("/") ? ossConfig.getUrl() : ossConfig.getUrl() + "/";
            return baseUrl + fullObjectName;
        } catch (OSSException oe) {
            log.error("OSS上传异常 - 错误码：{}，错误信息：{}", oe.getErrorCode(), oe.getErrorMessage());
            throw new RuntimeException("文件上传失败：" + oe.getErrorMessage());
        } catch (ClientException ce) {
            log.error("OSS客户端异常 - 错误信息：{}", ce.getMessage());
            throw new RuntimeException("文件上传失败：客户端连接异常");
        } finally {
            closeOssClient();
        }
    }

    /**
     * 从OSS删除文件
     * @param filePath OSS文件路径（如：avatar/xxx.jpg）
     */
    public void delete(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            throw new RuntimeException("文件路径不能为空");
        }
        initOssClient();
        try {
            // 如果传入的是完整URL，截取avatar开头的路径
            String objectName = filePath.contains("avatar/") ? filePath.substring(filePath.indexOf("avatar/")) : filePath;
            ossClient.deleteObject(ossConfig.getBucketName(), objectName);
            log.info("OSS文件删除成功：{}", objectName);
        } catch (OSSException oe) {
            log.error("OSS删除异常 - 错误码：{}，错误信息：{}", oe.getErrorCode(), oe.getErrorMessage());
            throw new RuntimeException("文件删除失败：" + oe.getErrorMessage());
        } catch (ClientException ce) {
            log.error("OSS客户端异常 - 错误信息：{}", ce.getMessage());
            throw new RuntimeException("文件删除失败：客户端连接异常");
        } finally {
            closeOssClient();
        }
    }

    /**
     * 从OSS下载文件
     * @param filePath OSS文件路径（如：avatar/xxx.jpg）
     * @return 文件输入流
     */
    public InputStream download(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            throw new RuntimeException("文件路径不能为空");
        }
        initOssClient();
        try {
            // 如果传入的是完整URL，截取avatar开头的路径
            String objectName = filePath.contains("avatar/") ? filePath.substring(filePath.indexOf("avatar/")) : filePath;
            return ossClient.getObject(ossConfig.getBucketName(), objectName).getObjectContent();
        } catch (OSSException oe) {
            log.error("OSS下载异常 - 错误码：{}，错误信息：{}", oe.getErrorCode(), oe.getErrorMessage());
            throw new RuntimeException("文件下载失败：" + oe.getErrorMessage());
        } catch (ClientException ce) {
            log.error("OSS客户端异常 - 错误信息：{}", ce.getMessage());
            throw new RuntimeException("文件下载失败：客户端连接异常");
        }
    }

    /**
     * 关闭OSS客户端
     */
    private void closeOssClient() {
        if (ossClient != null) {
            ossClient.shutdown();
            ossClient = null;
        }
    }
}