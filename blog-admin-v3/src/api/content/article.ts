import request from "@/utils/request";

class ArticleAPI {
  /**
   * 获取获取文章列表信息
   *
   * @returns 文章名称、作者、状态
   */
  static getArticleList() {
    return request<any, ArticleInfo>({
      url: "/api/article/page",
      method: "get",
    });
  }

   /**
   * 获取获取文章详情信息
   *
   * @returns 文章详情信息，包括状态和内容
   */
  static getArticleDetail(id: string) {
    return request<any, ArticleInfo>({
      url: `/api/article/detail/${id}`,
      method: "get",
    });
  }

   /**
   * 新增文章
   *
   * @returns 登录用户昵称、头像信息，包括角色和权限
   */
  static create(data: ArticleInfo) {
    return request<any, ArticleResult>({
      url: "/api/article/add",
      method: "post",
      data: data,
    });
  }

   /**
   * 修改文章
   *
   * @returns 登录用户昵称、头像信息，包括角色和权限
   */
    static update(data: ArticleInfo) {
    return request<any, ArticleResult>({
      url: "/api/article/edit",
      method: "post",
      data: data,
    });
  }

  /**
   * 修改文章
   *
   * @returns 登录用户昵称、头像信息，包括角色和权限
   */
    static deleteByIds(id: Array<number>) {
    return request<any, ArticleResult>({
      url: `/api/article/delete/${id}`,
      method: "delete"
    });
  }

}


export default ArticleAPI;
/**
 * Article 文章类型定义
 */


export interface ArticleResult { 

}

/** 登录用户信息 */
export interface ArticleInfo {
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

/** 文章查询参数 */
export interface ArticleQueryParams {
    /** 页码 */
  pageNum?: number;
  /** 页数 */
  pageSize?: number;
  /** 文章标题关键字 */
  title?: string;
  /** 状态 */
  status?: number;
  /** 分类 */
  categoryId?: number;
  /** 作者 */
  authorId?: number;
}

/** 部门视图对象 */
export interface ArticleItem {
  /** 子部门 */
  children?: ArticleItem[];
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
export interface ArticleForm {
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
