package com.erp.wms.service;

import com.erp.common.result.PageResult;
import com.erp.wms.domain.dto.InventoryDTO;
import com.erp.wms.domain.dto.InventoryQueryDTO;
import com.erp.wms.domain.vo.InventoryDetailVO;
import com.erp.wms.domain.vo.InventoryVO;

/**
 * 盘点服务接口
 */
public interface IInventoryService {

    /**
     * 分页查询盘点单
     */
    PageResult<InventoryVO> queryPage(InventoryQueryDTO query);

    /**
     * 获取盘点单详情
     */
    InventoryDetailVO getDetailById(Long id);

    /**
     * 新增盘点单
     */
    Long addInventory(InventoryDTO dto);

    /**
     * 编辑盘点单
     */
    void updateInventory(InventoryDTO dto);

    /**
     * 删除盘点单
     */
    void deleteInventory(Long id);

    /**
     * 提交审核
     */
    void submitAudit(Long id);

    /**
     * 审核盘点单
     */
    void auditInventory(Long id, Boolean passed, String remark);

    /**
     * 取消盘点单
     */
    void cancelInventory(Long id);
}
