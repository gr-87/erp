package com.erp.base.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 仓库DTO
 */
@Data
public class WarehouseDTO {

    /** 仓库编码 */
    private String warehouseCode;

    /** 仓库名称 */
    @NotBlank(message = "仓库名称不能为空")
    private String warehouseName;

    /** 类型(1主仓 2分仓 3退货仓 4次品仓) */
    private Integer warehouseType;

    /** 地址 */
    private String address;

    /** 负责人 */
    private String manager;

    /** 联系电话 */
    private String phone;

    /** 排序 */
    private Integer sort;

    /** 状态(0停用 1启用) */
    private Integer status;

    /** 备注 */
    private String remark;
}
