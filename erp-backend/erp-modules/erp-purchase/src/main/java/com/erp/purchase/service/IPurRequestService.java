package com.erp.purchase.service;

import com.erp.common.result.PageResult;
import com.erp.purchase.domain.dto.PurRequestDTO;
import com.erp.purchase.domain.dto.PurRequestQueryDTO;
import com.erp.purchase.domain.vo.PurRequestDetailVO;
import com.erp.purchase.domain.vo.PurRequestVO;

/**
 * 采购申请服务接口
 */
public interface IPurRequestService {

    /**
     * 分页查询采购申请
     */
    PageResult<PurRequestVO> queryPage(PurRequestQueryDTO query);

    /**
     * 获取采购申请详情
     */
    PurRequestDetailVO getDetailById(Long id);

    /**
     * 新增采购申请
     */
    Long addRequest(PurRequestDTO dto);

    /**
     * 修改采购申请
     */
    void updateRequest(Long id, PurRequestDTO dto);

    /**
     * 删除采购申请
     */
    void deleteRequest(Long id);

    /**
     * 提交采购申请
     */
    void submitRequest(Long id);

    /**
     * 审核采购申请
     */
    void auditRequest(Long id, Boolean approved, String auditRemark);

    /**
     * 采购申请转订单
     */
    Long convertToOrder(Long id, Long supplierId, Long warehouseId, String expectDate);
}
