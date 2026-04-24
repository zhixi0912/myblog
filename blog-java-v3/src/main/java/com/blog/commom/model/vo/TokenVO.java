package com.blog.commom.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录统一返回VO（仅包含token相关字段）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "登录返回结果")
public class TokenVO {
    @Schema(description = "令牌")
    private String token;

    @Schema(description = "令牌类型（固定为Bearer）")
    private String tokenType;

    @Schema(description = "过期时间（单位：秒）")
    private Long expiresIn;
}