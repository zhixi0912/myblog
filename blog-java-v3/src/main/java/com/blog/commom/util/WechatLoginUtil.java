package com.blog.commom.util;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 微信登录工具类（封装微信官方接口）
 */
@Component
@Slf4j
public class WechatLoginUtil {
    // 微信小程序/公众号配置（根据你的场景选择，这里以小程序为例）
    @Value("${wechat.appid}")
    private String appid;
    @Value("${wechat.secret}")
    private String secret;
    // 微信获取openid的接口地址
    private static final String WECHAT_CODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";

    /**
     * 通过code获取微信openid和unionid（小程序登录）
     * @param code 前端获取的微信临时授权码
     * @return 包含openid/unionid的JSONObject
     */
    public JSONObject getWechatUserInfo(String code) {
        if (code == null || code.isEmpty()) {
            throw new RuntimeException("微信授权code不能为空");
        }
        // 拼接请求参数
        String url = WECHAT_CODE2SESSION_URL + "?appid=" + appid + "&secret=" + secret + "&js_code=" + code + "&grant_type=authorization_code";
        try {
            // 调用微信接口
            String result = HttpUtil.get(url);
            JSONObject json = JSONUtil.parseObj(result);
            // 检查微信返回的错误码
            if (json.containsKey("errcode") && json.getInt("errcode") != 0) {
                log.error("微信code解析失败：{}", json.getStr("errmsg"));
                throw new RuntimeException("微信授权失败：" + json.getStr("errmsg"));
            }
            return json;
        } catch (Exception e) {
            log.error("调用微信接口异常", e);
            throw new RuntimeException("微信登录接口调用失败");
        }
    }

    /**
     * 公众号/PC扫码登录（获取openid，按需扩展）
     * @param code 公众号授权code
     * @return openid/unionid
     */
    public JSONObject getWechatMpUserInfo(String code) {
        // 公众号登录接口：https://api.weixin.qq.com/sns/oauth2/access_token
        // 按需实现，逻辑和小程序类似
        return new JSONObject();
    }
}