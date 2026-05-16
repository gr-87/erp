package com.erp.base.domain.dto;

import lombok.Data;

/**
 * 供应商查询DTO
 */
@Data
public class SupplierQueryDTO {

    /** 供应商编码 */
    private String supplierCode;

    /** 供应商名称 */
    private String supplierName;

    /** 等级 */
    private Integer level;

    /** 状态 */
    private Integer status;

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;
}
