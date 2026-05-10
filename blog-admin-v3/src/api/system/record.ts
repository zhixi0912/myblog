import request from "@/utils/request";

const RECORD_BASE_URL = "/api/record";

const RecordAPI = {
  /** 获取访问记录分页列表 */
  getPage(queryParams: RecordQueryParams) {
    return request<any, PageResult<RecordItem>>({
      url: `${RECORD_BASE_URL}`,
      method: "get",
      params: queryParams,
    });
  },

  /** 获取访问趋势统计 */
  getVisitTrend(queryParams: VisitTrendQueryParams) {
    return request<any, VisitTrendDetail>({
      url: `${RECORD_BASE_URL}/analytics/trend`,
      method: "get",
      params: queryParams,
    });
  },

  /** 获取访问概览统计 */
  getVisitOverview() {
    return request<any, VisitOverviewDetail>({
      url: `${RECORD_BASE_URL}/analytics/overview`,
      method: "get",
    });
  },
};

export default RecordAPI;

/**
 * Record 访问记录类型定义
 */

import type { BaseQueryParams } from "@/api/common";

/** 访问记录分页查询参数 */
export interface RecordQueryParams extends BaseQueryParams {
  /** 搜索关键字(IP/操作人) */
  keywords?: string;
  /** 操作时间 */
  createTime?: [string, string];
}

/** 访问记录分页对象 */
export interface RecordItem {
  /** 访问记录ID */
  id: number;
  /** 模块 */
  module?: string;
  /** 操作类型 */
  actionType?: string;
  /** 操作标题 */
  title?: string;
  /** 自定义访问记录内容 */
  content?: string;
  /** 操作人ID */
  operatorId?: number;
  /** 操作人名称 */
  operatorName?: string;
  /** 请求路径 */
  requestUri?: string;
  /** 请求方法 */
  requestMethod?: string;
  /** IP地址 */
  ip?: string;
  /** 地区 */
  region?: string;
  /** 设备 */
  device?: string;
  /** 浏览器 */
  browser?: string;
  /** 操作系统 */
  os?: string;
  /** 状态：0失败 1成功 */
  status?: number;
  /** 执行时间(毫秒) */
  executionTime?: number;
  /** 错误信息 */
  errorMsg?: string;
  /** 操作时间 */
  createTime?: string;
}

/** 访问记录表单对象 */
export interface categoryForm {
  /** 访问记录ID */
  id: number;
  /** 模块 */
  module?: string;
  /** 操作类型 */
  actionType?: string;
  /** 操作标题 */
  title?: string;
  /** 自定义访问记录内容 */
  content?: string;
  /** 操作人ID */
  operatorId?: number;
  /** 操作人名称 */
  operatorName?: string;
  /** 请求路径 */
  requestUri?: string;
  /** 请求方法 */
  requestMethod?: string;
  /** IP地址 */
  ip?: string;
  /** 地区 */
  region?: string;
  /** 设备 */
  device?: string;
  /** 浏览器 */
  browser?: string;
  /** 操作系统 */
  os?: string;
  /** 状态：0失败 1成功 */
  status?: number;
  /** 执行时间(毫秒) */
  executionTime?: number;
  /** 错误信息 */
  errorMsg?: string;
  /** 操作时间 */
  createTime?: string;
}
/** 访问趋势查询参数 */
export interface VisitTrendQueryParams {
  /** 开始日期 */
  startDate: string;
  /** 结束日期 */
  endDate: string;
}

/** 访问趋势视图对象 */
export interface VisitTrendDetail {
  /** 日期列表 */
  dates: string[];
  /** 浏览量(PV)列表 */
  pvList: number[];
  /** 访客数(UV)列表 */
  uvList: number[];
}

/** 访问概览视图对象 */
export interface VisitOverviewDetail {
  /** 今日独立访客数(UV) */
  todayUvCount: number;
  /** 累计独立访客数(UV) */
  totalUvCount: number;
  /** 独立访客增长率 */
  uvGrowthRate: number;
  /** 今日页面浏览量(PV) */
  todayPvCount: number;
  /** 累计页面浏览量(PV) */
  totalPvCount: number;
  /** 页面浏览量增长率 */
  pvGrowthRate: number;
}
