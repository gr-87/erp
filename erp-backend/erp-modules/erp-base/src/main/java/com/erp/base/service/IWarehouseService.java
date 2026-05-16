package com.erp.base.service;

import com.erp.base.domain.dto.WarehouseDTO;
import com.erp.base.domain.entity.BaseWarehouse;

import java.util.List;

/**
 * 仓库服务接口
 */
public interface IWarehouseService {

    /**
     * 查询仓库列表
     */
    List<BaseWarehouse> list(String warehouseName, Integer warehouseType, Integer status);

    /**
     * 获取所有启用的仓库
     */
    List<BaseWarehouse> listAllEnabled();

    /**
     * 根据ID获取仓库
     */
    BaseWarehouse getById(Long id);

    /**
     * 新增仓库
     */
    Long addWarehouse(WarehouseDTO dto);

    /**
     * 修改仓库
     */
    void updateWarehouse(Long id, WarehouseDTO dto);

    /**
     * 删除仓库
     */
    void deleteWarehouse(Long id);
}
