import request from "@/utils/request";

class CollectAPI {
  /**
   * 获取获取收藏信息
   *
   * @returns 收藏名称、作者、状态
   */
  static getPageList(queryParams?: CollectQueryParams) {
    return request<any, CollectInfo>({
      url: "/api/collect/page",
      method: "get",
      params: queryParams,
    });
  }

  /**
   * 获取获取收藏详情信息
   *
   * @returns 收藏详情信息，包括状态和内容
   */
  static getDetail(id: string) {
    return request<any, CollectInfo>({
      url: `/api/collect/detail/${id}`,
      method: "get",
    });
  }

  /**
   * 新增收藏
   *
   * @returns 评论用户昵称、头像信息，包括角色和权限
   */
  static create(data: CollectInfo) {
    return request<any, CollectResult>({
      url: "/api/collect/add",
      method: "post",
      data: data,
    });
  }

  /**
   * 修改收藏
   *
   * @returns 评论用户昵称、头像信息，包括角色和权限
   */
  static update(data: CollectInfo) {
    return request<any, CollectResult>({
      url: "/api/collect/edit",
      method: "post",
      data: data,
    });
  }

  /**
   * 删除收藏
   *
   * @returns 评论用户昵称、头像信息，包括角色和权限
   */
  static deleteByIds(ids: Array<number>) {
    return request<any, CollectResult>({
      url: `/api/collect/delete`,
      method: "delete",
      data: ids,
    });
  }
}

export default CollectAPI;
/**
 * Collect 收藏类型定义
 */

export interface CollectResult {}

/** 评论用户信息 */
export interface CollectInfo {
  /** 收藏ID */
  id?: number;

  /** 收藏标题 */
  title?: string;

  /** 收藏封面 */
  cover?: string;

  /** 浏览量 */
  view_count?: string;

  /** 状态 */
  status: string[];

  /** 权限 */
  // perms: string[];
}

/** 收藏查询参数 */
export interface CollectQueryParams {
  /** 页码 */
  pageNum?: number;
  /** 页数 */
  pageSize?: number;
  /** 收藏标题关键字 */
  keywords?: string;
  /** 状态 */
  status?: number;
  /** 分类 */
  categoryId?: number;
}

/** 部门视图对象 */
export interface CollectItem {
  /** 子部门 */
  children?: CollectItem[];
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
export interface CollectForm {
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
