import request from "@/utils/request";

class CommentAPI {
  /**
   * 获取获取评论信息
   *
   * @returns 评论名称、作者、状态
   */
  static getPage(queryParams?: CommentQueryParams) {
    return request<any, CommentInfo>({
      url: "/api/comment/page",
      method: "get",
      params: queryParams,
    });
  }

  /**
   * 获取获取评论详情信息
   *
   * @returns 评论详情信息，包括状态和内容
   */
  static getDetail(id: string) {
    return request<any, CommentInfo>({
      url: `/api/comment/detail/${id}`,
      method: "get",
    });
  }

  /**
   * 新增评论
   *
   * @returns 评论昵称、头像信息，包括角色和权限
   */
  static create(data: CommentInfo) {
    return request<any, CommentResult>({
      url: "/api/comment/add",
      method: "post",
      data: data,
    });
  }

  /**
   * 修改评论
   *
   * @returns 评论昵称、头像信息，包括角色和权限
   */
  static update(data: CommentInfo) {
    return request<any, CommentResult>({
      url: "/api/comment/edit",
      method: "post",
      data: data,
    });
  }

  /**
   * 修改评论
   *
   * @returns 评论昵称、头像信息，包括角色和权限
   */
  static audit(data: CommentInfo) {
    return request<any, CommentResult>({
      url: "/api/comment/audit",
      method: "post",
      data: data,
    });
  }

  /**
   * 删除评论
   *
   * @returns 评论昵称、头像信息，包括角色和权限
   */
  static deleteByIds(ids: Array<number>) {
    return request<any, CommentResult>({
      url: `/api/comment/delete`,
      method: "delete",
      data: ids,
    });
  }
}

export default CommentAPI;
/**
 * Comment 评论类型定义
 */

export interface CommentResult {}

/** 评论信息 */
export interface CommentInfo {
  /** 评论ID */
  id?: number;

  /** 评论标题 */
  title?: string;

  /** 评论封面 */
  cover?: string;

  /** 浏览量 */
  view_count?: string;

  /** 状态 */
  status: string[];

  /** 权限 */
  // perms: string[];
}

/** 评论查询参数 */
export interface CommentQueryParams {
  /** 页码 */
  pageNum?: number;
  /** 页数 */
  pageSize?: number;
  /** 评论标题关键字 */
  keywords?: string;
  /** 状态 */
  status?: number;
  /** 分类 */
  categoryId?: number;
}

/** 部门视图对象 */
export interface CommentItem {
  /** 子部门 */
  children?: CommentItem[];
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
export interface CommentForm {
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
