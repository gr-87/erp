package com.erp.sale.domain.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 销售发货查询DTO
 */
@Data
public class SaleDeliveryQueryDTO {

    /** 发货单号 */
    private String deliveryNo;

    /** 销售订单号 */
    private String orderNo;

    /** 客户ID */
    private Long customerId;

    /** 仓库ID */
    private Long warehouseId;

    /** 状态 */
    private Integer status;

    /** 开始日期 */
    private LocalDate startDate;

    /** 结束日期 */
    private LocalDate endDate;

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;
}
