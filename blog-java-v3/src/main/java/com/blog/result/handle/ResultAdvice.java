package com.blog.result.handle;

import cn.hutool.json.JSONUtil;
import com.blog.commom.result.Result;
import io.micrometer.common.lang.NonNullApi;
import io.micrometer.common.lang.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * 统一结果封装增强器
 * @author blogpro
 */
@RestControllerAdvice(basePackages = "com.blog.controller")
@NonNullApi
public class ResultAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(@Nullable Object body, MethodParameter returnType,
                                  MediaType selectedContentType, Class selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {

        // =============== 核心修复：如果已经是 Result，直接返回，不再次包装 ===============
        if (body instanceof Result) {
            return body;
        }

        // 字符串特殊处理
        if (body instanceof String) {
            return JSONUtil.toJsonStr(Result.success(body));
        }

        // 其他类型统一封装
        return Result.success(body);
    }
}