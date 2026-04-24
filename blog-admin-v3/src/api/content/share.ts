import request from "@/utils/request";

class ShareAPI {
  /**
   * 获取获取分享信息
   *
   * @returns 分享名称、作者、状态
   */
  static getPageList(queryParams?: ShareQueryParams) {
    return request<any, ShareInfo>({
      url: "/api/share/page",
      method: "get",
      params: queryParams,
    });
  }

  /**
   * 获取获取分享详情信息
   *
   * @returns 分享详情信息，包括状态和内容
   */
  static getDetail(id: string) {
    return request<any, ShareInfo>({
      url: `/api/share/detail/${id}`,
      method: "get",
    });
  }

  /**
   * 新增分享
   *
   * @returns 分享用户昵称、头像信息，包括角色和权限
   */
  static create(data: ShareInfo) {
    return request<any, ShareResult>({
      url: "/api/share/add",
      method: "post",
      data: data,
    });
  }

  /**
   * 修改分享
   *
   * @returns 分享用户昵称、头像信息，包括角色和权限
   */
  static update(data: ShareInfo) {
    return request<any, ShareResult>({
      url: "/api/share/edit",
      method: "post",
      data: data,
    });
  }

  /**
   * 删除分享
   *
   * @returns 分享用户昵称、头像信息，包括角色和权限
   */
  static deleteByIds(ids: Array<number>) {
    return request<any, ShareResult>({
      url: `/api/share/delete`,
      method: "delete",
      data: ids,
    });
  }
}

export default ShareAPI;
/**
 * Share 分享类型定义
 */

export interface ShareResult {}

/** 分享用户信息 */
export interface ShareInfo {
  /** 分享ID */
  id?: number;

  /** 分享标题 */
  title?: string;

  /** 分享封面 */
  cover?: string;

  /** 浏览量 */
  view_count?: string;

  /** 状态 */
  status: string[];

  /** 权限 */
  // perms: string[];
}

/** 分享查询参数 */
export interface ShareQueryParams {
  /** 页码 */
  pageNum?: number;
  /** 页数 */
  pageSize?: number;
  /** 分享标题关键字 */
  keywords?: string;
  /** 状态 */
  status?: number;
  /** 分类 */
  categoryId?: number;
}

/** 部门视图对象 */
export interface ShareItem {
  /** 子部门 */
  children?: ShareItem[];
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
export interface ShareForm {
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
