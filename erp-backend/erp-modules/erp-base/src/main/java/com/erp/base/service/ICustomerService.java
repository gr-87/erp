package com.erp.base.service;

import com.erp.base.domain.dto.CustomerDTO;
import com.erp.base.domain.dto.CustomerQueryDTO;
import com.erp.base.domain.entity.BaseCustomer;
import com.erp.common.result.PageResult;

import java.util.List;

/**
 * 客户服务接口
 */
public interface ICustomerService {

    /**
     * 分页查询客户
     */
    PageResult<BaseCustomer> queryPage(CustomerQueryDTO query);

    /**
     * 获取所有启用的客户
     */
    List<BaseCustomer> listAllEnabled();

    /**
     * 根据ID获取客户
     */
    BaseCustomer getById(Long id);

    /**
     * 新增客户
     */
    Long addCustomer(CustomerDTO dto);

    /**
     * 修改客户
     */
    void updateCustomer(Long id, CustomerDTO dto);

    /**
     * 删除客户
     */
    void deleteCustomer(Long id);
}
