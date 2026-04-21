import request from "@/utils/request";

class AdminAPI {
  /**
   * 获取获取 管理员列表信息
   *
   * @returns  管理员名称、作者、状态
   */
  static getAdminList(params: any) {
    return request<any, adminInfo>({
      url: "/api/adminManage/list",
      method: "get",
      params: params,
    });
  }

  /**
   * 获取获取 管理员详情信息
   *
   * @returns  管理员详情信息，包括状态和内容
   */
  static getAdminDetail(id: string) {
    return request<any, adminInfo>({
      url: `/api/adminManage/self/info?adminId=${id}`,
      method: "get",
    });
  }

  /**
   * 新增 管理员
   *
   * @returns 登录用户昵称、头像信息，包括角色和权限
   */
  static create(data: adminInfo) {
    return request<any, adminResult>({
      url: "/api/adminManage/add",
      method: "post",
      data: data,
    });
  }

  /**
   * 修改 管理员
   *
   * @returns 登录用户昵称、头像信息，包括角色和权限
   */
  static update(data: adminInfo) {
    return request<any, adminResult>({
      url: "/api/adminManage/edit",
      method: "post",
      data: data,
    });
  }

  /**
   * 删除 管理员
   *
   * @returns 登录用户昵称、头像信息，包括角色和权限
   */
  static deleteByIds(ids: Array<number>) {
    return request<any, adminResult>({
      url: `/api/adminManage/delete`,
      method: "delete",
      data: ids,
    });
  }
  /**
   * 重置普通 管理员密码
   *
   * @returns 登录用户昵称、头像信息，包括角色和权限
   */
  static resetPassword(id: string) {
    return request<any, adminResult>({
      url: `/api/adminManage/resetPassword/${id}`,
      method: "get",
    });
  }
}
// reset-password
export default AdminAPI;
/**
 * admin  管理员类型定义
 */

export interface adminResult {
  /** 管理员ID */
  id?: number;

  /** 用户名 */
  username?: string;

  /** 昵称 */
  nickname?: string;

  /** 电话 */
  phone?: string;
  /** 邮箱 */
  email?: string;

  /** 简单 */
  intro?: string;

  /** 头像URL */
  avatar?: string;
}

/** 管理员信息 */
export interface adminInfo {
  /** 用户ID */
  id?: number;

  /** 用户名 */
  username?: string;

  /** 昵称 */
  nickname?: string;

  /** 头像URL */
  avatar?: string;

  /** 角色 */
  // roles: string[];

  /** 权限 */
  // perms: string[];
}

/**  管理员查询参数 */
export interface adminQueryParams {
  /** 页码 */
  pageNum?: number;
  /** 页数 */
  pageSize?: number;
  /**  关键字 */
  keywords?: string;
  /** 状态 */
  status?: number;
}

/** 管理员视图对象 */
export interface adminItem {
  /** 管理员ID */
  id?: number;

  /** 用户名 */
  username?: string;

  /** 昵称 */
  nickname?: string;

  /** 电话 */
  phone?: string;
  /** 邮箱 */
  email?: string;

  /** 简单 */
  intro?: string;

  /** 头像URL */
  avatar?: string;
}

/** 管理员表单对象 */
export interface adminForm {
  /** 管理员ID */
  id?: number;

  /** 用户名 */
  username?: string;

  /** 昵称 */
  nickname?: string;

  /** 电话 */
  phone?: string;
  /** 邮箱 */
  email?: string;

  /** 简单 */
  intro?: string;
}
