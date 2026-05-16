package com.erp.base.domain.dto;

import lombok.Data;

/**
 * 客户查询DTO
 */
@Data
public class CustomerQueryDTO {

    /** 客户编码 */
    private String customerCode;

    /** 客户名称 */
    private String customerName;

    /** 类型 */
    private Integer customerType;

    /** 等级 */
    private Integer level;

    /** 状态 */
    private Integer status;

    /** 所属销售员ID */
    private Long salesmanId;

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;
}
