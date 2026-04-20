import request from "@/utils/request";

class AuthAPI {
  /** 登录 接口*/
  static login(data: LoginData) {
    return request<any, LoginResult>({
      url: "/api/user/login",
      method: "post",
      data: data,
    });
  }

  /** 注销 接口*/
  static logout() {
    return request({
      url: "/api/auth/logout",
      method: "delete",
    });
  }

  /** 获取验证码 接口*/
  static getCaptcha() {
    return request<any, CaptchaResult>({
      url: "/api/captcha/graph-captcha",
      method: "get",
    });
  }
}

export default AuthAPI;

/** 登录请求参数 */
export interface LoginData {
  /** 用户名 */
  username: string;
  /** 密码 */
  password: string;
  /** 验证码缓存key */
  captchaId: string;
  /** 登录类型 */
  type: string;
  /** 验证码 */
  captcha: string;
}

/** 登录响应 */
export interface LoginResult {
  /** 访问token */
  token?: string;
}

/** 验证码响应 */
export interface CaptchaResult {
  /** 验证码缓存key */
  captchaId: string;
  /** 验证码图片Base64字符串 */
  captchaImage: string;
}
