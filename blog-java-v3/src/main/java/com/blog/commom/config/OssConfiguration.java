package com.blog.commom.config;

import com.blog.commom.model.dto.OssConfigDTO;
import com.blog.commom.util.AliOssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 配置类，用于创建AliOSSUtil（适配单参构造函数）
 */
@Configuration
@Slf4j
public class OssConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public AliOssUtil aliOssUtil(OssConfigDTO ossConfigDTO) {
        log.info("开始创建阿里云文件上传工具类：{}", ossConfigDTO);
        // 直接传入OssConfigDTO对象（匹配工具类的单参构造）
        return new AliOssUtil(ossConfigDTO);
    }
}