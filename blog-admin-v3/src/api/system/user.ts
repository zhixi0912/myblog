import request from "@/utils/request";

class UserAPI {
  /**
   * 获取获取 访客信息
   *
   * @returns  访客名称、作者、状态
   */
  static getUserList() {
    return request<any, userInfo>({
      url: "/api/user/list",
      method: "get",
    });
  }

  /**
   * 获取获取 登录用户信息
   *
   * @returns  访客详情信息，包括状态和内容
   */
  static getUserInfo() {
    return request<any, userInfo>({
      url: `/api/user/info`,
      method: "get",
    });
  }

  /**
   * 获取获取 访客详情信息
   *
   * @returns  访客详情信息，包括状态和内容
   */
  static getUserDetail(ids: string) {
    return request<any, userInfo>({
      url: `/api/user/detail`,
      method: "get",
      data: ids,
    });
  }

  /**
   * 新增 访客
   *
   * @returns 登录用户昵称、头像信息，包括角色和权限
   */
  static create(data: userInfo) {
    return request<any, userResult>({
      url: "/api/user/add",
      method: "post",
      data: data,
    });
  }

  /**
   * 修改 访客
   *
   * @returns 登录用户昵称、头像信息，包括角色和权限
   */
  static update(data: userInfo) {
    return request<any, userResult>({
      url: "/api/user/update",
      method: "post",
      data: data,
    });
  }

  /**
   * 删除 访客
   *
   * @returns 登录用户昵称、头像信息，包括角色和权限
   */
  static deleteByIds(ids: Array<number>) {
    return request<any, userResult>({
      url: `/api/user/delete`,
      method: "delete",
      data: ids,
    });
  }
}

export default UserAPI;
/**
 * user  访客类型定义
 */

export interface userResult {}

/** 登录用户信息 */
export interface userInfo {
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

/**  访客查询参数 */
export interface userQueryParams {
  /** 页码 */
  pageNum?: number;
  /** 页数 */
  pageSize?: number;
  /**  访客标题关键字 */
  title?: string;
  /** 状态 */
  status?: number;
  /** 分类 */
  categoryId?: number;
  /** 作者 */
  authorId?: number;
}

/** 部门视图对象 */
export interface userItem {
  /** 子部门 */
  children?: userItem[];
  /** 创建时间 */
  createTime?: Date;
  /** 部门ID */
  id?: string;
  /** 部门名称 */
  name?: string;
  /** 父部门ID */
  parentId?: string;
  /** 排序 */
  sort?: number;
  /** 状态(1:启用；0:禁用) */
  status?: number;
  /** 父节点ID路径 */
  treePath?: string;
  /** 修改时间 */
  updateTime?: Date;
}

/** 部门表单对象 */
export interface userForm {
  /** 部门ID */
  id?: string;
  /** 部门名称 */
  name?: string;
  /** 部门编号 */
  code?: string;
  /** 父部门ID */
  parentId?: string;
  /** 排序 */
  sort?: number;
  /** 状态(1:启用；0:禁用) */
  status?: number;
}
