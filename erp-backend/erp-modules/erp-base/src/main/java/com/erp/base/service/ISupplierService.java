package com.erp.base.service;

import com.erp.base.domain.dto.SupplierDTO;
import com.erp.base.domain.dto.SupplierQueryDTO;
import com.erp.base.domain.entity.BaseSupplier;
import com.erp.common.result.PageResult;

import java.util.List;

/**
 * 供应商服务接口
 */
public interface ISupplierService {

    /**
     * 分页查询供应商
     */
    PageResult<BaseSupplier> queryPage(SupplierQueryDTO query);

    /**
     * 获取所有启用的供应商
     */
    List<BaseSupplier> listAllEnabled();

    /**
     * 根据ID获取供应商
     */
    BaseSupplier getById(Long id);

    /**
     * 新增供应商
     */
    Long addSupplier(SupplierDTO dto);

    /**
     * 修改供应商
     */
    void updateSupplier(Long id, SupplierDTO dto);

    /**
     * 删除供应商
     */
    void deleteSupplier(Long id);

    /**
     * 修改供应商状态
     */
    void updateStatus(Long id, Integer status);
}
