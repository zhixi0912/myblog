import request from "@/utils/request";

class LikeAPI {
  /**
   * 获取获取点赞信息
   *
   * @returns 点赞名称、作者、状态
   */
  static getPageList(queryParams?: LikeQueryParams) {
    return request<any, LikeInfo>({
      url: "/api/Like/page",
      method: "get",
      params: queryParams,
    });
  }

  /**
   * 获取获取点赞详情信息
   *
   * @returns 点赞详情信息，包括状态和内容
   */
  static getDetail(id: string) {
    return request<any, LikeInfo>({
      url: `/api/Like/detail/${id}`,
      method: "get",
    });
  }

  /**
   * 新增点赞
   *
   * @returns 登录点赞昵称、头像信息，包括角色和权限
   */
  static create(data: LikeInfo) {
    return request<any, LikeResult>({
      url: "/api/Like/add",
      method: "post",
      data: data,
    });
  }

  /**
   * 修改点赞
   *
   * @returns 登录点赞昵称、头像信息，包括角色和权限
   */
  static update(data: LikeInfo) {
    return request<any, LikeResult>({
      url: "/api/Like/edit",
      method: "post",
      data: data,
    });
  }

  /**
   * 删除点赞
   *
   * @returns 登录点赞昵称、头像信息，包括角色和权限
   */
  static deleteByIds(ids: Array<number>) {
    return request<any, LikeResult>({
      url: `/api/Like/delete`,
      method: "delete",
      data: ids,
    });
  }
}

export default LikeAPI;
/**
 * Like 点赞类型定义
 */

export interface LikeResult {}

/** 登录点赞信息 */
export interface LikeInfo {
  /** 点赞ID */
  id?: number;

  /** 点赞标题 */
  title?: string;

  /** 点赞封面 */
  cover?: string;

  /** 浏览量 */
  view_count?: string;

  /** 状态 */
  status: string[];

  /** 权限 */
  // perms: string[];
}

/** 点赞查询参数 */
export interface LikeQueryParams {
  /** 页码 */
  pageNum?: number;
  /** 页数 */
  pageSize?: number;
  /** 点赞标题关键字 */
  keywords?: string;
  /** 状态 */
  status?: number;
  /** 分类 */
  categoryId?: number;
}

/** 部门视图对象 */
export interface LikeItem {
  /** 子部门 */
  children?: LikeItem[];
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
export interface LikeForm {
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
