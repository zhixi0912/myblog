import request from "@/utils/request";

class CategoryAPI {
  /**
   * 获取获取文章分类列表信息
   *
   * @returns 文章分类名称、作者、状态
   */
  static getCategoryList() {
    return request<any, categoryInfo>({
      url: "/api/article/category/page",
      method: "get",
    });
  }

   /**
   * 获取获取文章分类详情信息
   *
   * @returns 文章分类详情信息，包括状态和内容
   */
  static getCategoryDetail(id: string) {
    return request<any, categoryInfo>({
      url: `/api/article/category/detail/${id}`,
      method: "get",
    });
  }

   /**
   * 新增文章分类
   *
   * @returns 登录用户昵称、头像信息，包括角色和权限
   */
  static create(data: categoryInfo) {
    return request<any, categoryResult>({
      url: "/api/article/category/add",
      method: "post",
      data: data,
    });
  }

   /**
   * 修改文章分类
   *
   * @returns 登录用户昵称、头像信息，包括角色和权限
   */
    static update(data: categoryInfo) {
    return request<any, categoryResult>({
      url: "/api/article/category/edit",
      method: "post",
      data: data,
    });
  }

  /**
   * 修改文章分类
   *
   * @returns 登录用户昵称、头像信息，包括角色和权限
   */
    static deleteByIds(id: Array<number>) {
    return request<any, categoryResult>({
      url: `/api/article/category/delete/${id}`,
      method: "delete"
    });
  }

}


export default CategoryAPI;
/**
 * Category 文章分类类型定义
 */


export interface categoryResult { 

}

/** 登录用户信息 */
export interface categoryInfo {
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

/** 文章分类查询参数 */
export interface categoryQueryParams {
    /** 页码 */
  pageNum?: number;
  /** 页数 */
  pageSize?: number;
  /** 文章分类标题关键字 */
  title?: string;
  /** 状态 */
  status?: number;
  /** 分类 */
  categoryId?: number;
  /** 作者 */
  authorId?: number;
}

/** 部门视图对象 */
export interface categoryItem {
  /** 子部门 */
  children?: categoryItem[];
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
export interface categoryForm {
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
