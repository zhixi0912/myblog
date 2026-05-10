import request from "@/utils/request";

class BoardAPI {
  /**
   * 获取获取留言信息
   *
   * @returns 留言名称、作者、状态
   */
  static getPage(queryParams?: BoardQueryParams) {
    return request<any, BoardInfo>({
      url: "/api/message/page",
      method: "get",
      params: queryParams,
    });
  }

  /**
   * 获取获取留言详情信息
   *
   * @returns 留言详情信息，包括状态和内容
   */
  static getDetail(id: string) {
    return request<any, BoardInfo>({
      url: `/api/message/detail/${id}`,
      method: "get",
    });
  }

  /**
   * 新增留言
   *
   * @returns 留言用户昵称、头像信息，包括角色和权限
   */
  static create(data: BoardInfo) {
    return request<any, BoardResult>({
      url: "/api/message/add",
      method: "post",
      data: data,
    });
  }

  /**
   * 修改留言
   *
   * @returns 留言用户昵称、头像信息，包括角色和权限
   */
  static update(data: BoardInfo) {
    return request<any, BoardResult>({
      url: "/api/message/edit",
      method: "post",
      data: data,
    });
  }

  /**
   * 删除留言
   *
   * @returns 留言用户昵称、头像信息，包括角色和权限
   */
  static deleteByIds(ids: Array<number>) {
    return request<any, BoardResult>({
      url: `/api/message/delete`,
      method: "delete",
      data: ids,
    });
  }
}

export default BoardAPI;
/**
 * Board 留言类型定义
 */

export interface BoardResult {}

/** 留言用户信息 */
export interface BoardInfo {
  /** 留言ID */
  id?: number;

  /** 留言标题 */
  title?: string;

  /** 留言封面 */
  cover?: string;

  /** 浏览量 */
  view_count?: string;

  /** 状态 */
  status: string[];

  /** 权限 */
  // perms: string[];
}

/** 留言查询参数 */
export interface BoardQueryParams {
  /** 页码 */
  pageNum?: number;
  /** 页数 */
  pageSize?: number;
  /** 留言标题关键字 */
  keywords?: string;
  /** 状态 */
  status?: number;
  /** 分类 */
  categoryId?: number;
}

/** 部门视图对象 */
export interface BoardItem {
  /** 子部门 */
  children?: BoardItem[];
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
export interface BoardForm {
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
