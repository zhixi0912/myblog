package com.blog.commom.result;

import com.blog.commom.enumerate.ResultEnum;
import lombok.Data;

/**
 * @author blogpro
 */
@Data
public class Result<T> {

    // 操作代码
    Integer code;

    // 提示信息
    String message;

    // 结果数据
    T data;

    // ========== 构造器（保留原有，补充注释） ==========
    public Result(ResultEnum resultCode) {
        this.code = resultCode.code();
        this.message = resultCode.message();
    }

    public Result(ResultEnum resultCode, T data) {
        this.code = resultCode.code();
        this.message = resultCode.message();
        this.data = data;
    }

    public Result(String message) {
        this.message = message;
    }

    public Result(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    // ========== 成功返回封装（保留原有，优化泛型） ==========
    // 成功返回封装-无数据
    public static Result<String> success() {
        return new Result<String>(ResultEnum.SUCCESS);
    }

    // 成功返回封装-带数据
    public static <T> Result<T> success(T data) {
        return new Result<T>(ResultEnum.SUCCESS, data);
    }

    // 新增：成功返回-自定义提示语+数据（适配更多场景）
    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>(ResultEnum.SUCCESS, data);
        result.setMessage(message);
        return result;
    }

    // ========== 失败返回封装（核心修改：补充重载方法） ==========
    // 失败返回封装-使用默认提示信息
    public static Result<String> error() {
        return new Result<String>(ResultEnum.FAIL);
    }

    // 失败返回封装-使用返回结果枚举提示信息
    public static Result<String> error(ResultEnum resultCode) {
        return new Result<String>(resultCode);
    }

    // 失败返回封装-使用自定义提示信息（原有：修正默认code为500，而非0）
    public static Result<String> error(String message) {
        return new Result<String>(500, message); // 原0改为500，符合HTTP错误码规范
    }

    // 核心新增：失败返回-自定义code + 自定义message（适配你的调用场景）
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message);
    }

    // 新增：失败返回-枚举 + 自定义数据（可选，增强扩展性）
    public static <T> Result<T> error(ResultEnum resultCode, T data) {
        return new Result<>(resultCode, data);
    }
}