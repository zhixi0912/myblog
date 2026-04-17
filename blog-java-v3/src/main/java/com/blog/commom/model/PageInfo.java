package com.blog.commom.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 通用分页返回对象
 * @author blogpro
 */
@Data
@Schema(description = "分页返回结果")
public class PageInfo<T,Q> implements Serializable {
    @Schema(description = "当前页码")
    private Integer pageNum;

    @Schema(description = "页大小")
    private Integer pageSize;

    @Schema(description = "总记录数")
    private Long total;

    @Schema(description = "总页数")
    private Integer totalPage;

    @Schema(description = "分页数据列表")
    private List<T> list;

    @Schema(title = "查询条件")
    private Q params;
    // 构造器：通过总记录数和分页参数计算总页数
    public PageInfo(List<T> list, Long total, Integer pageNum, Integer pageSize) {
        this.list = list;
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        // 计算总页数（向上取整）
        this.totalPage = (int) Math.ceil((double) total / pageSize);
    }
}