package com.blog.commom.model.vo;

import lombok.Builder;
import lombok.Data;

/**
 * @author blogpro
 */
@Data
@Builder
public class SmsCaptchaVO {
    //手机号
    private  String phone;

}