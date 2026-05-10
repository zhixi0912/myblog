package com.blog.service;

import com.blog.commom.model.vo.CaptchaVO;

/**
 * @author blogpro
 */

public interface CaptchaService {
    /**
     *  生成图形验证码
     * @return 验证码视图对象
     */
     CaptchaVO getCaptcha();

    /**
     *  获取短信验证码
     * @param phone
     */

    void getSmsCaptcha(String phone);

}
