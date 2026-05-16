package com.erp.purchase.service;

import com.erp.common.result.PageResult;
import com.erp.purchase.domain.dto.PurOrderDTO;
import com.erp.purchase.domain.dto.PurOrderQueryDTO;
import com.erp.purchase.domain.vo.PurOrderDetailVO;
import com.erp.purchase.domain.vo.PurOrderVO;

import java.util.List;

/**
 * 采购订单服务接口
 */
public interface IPurOrderService {

    /**
     * 分页查询采购订单
     */
    PageResult<PurOrderVO> queryPage(PurOrderQueryDTO query);

    /**
     * 获取采购订单详情
     */
    PurOrderDetailVO getDetailById(Long id);

    /**
     * 获取待入库的采购订单
     */
    List<PurOrderVO> getPendingReceiptOrders();

    /**
     * 新增采购订单
     */
    Long addOrder(PurOrderDTO dto);

    /**
     * 修改采购订单
     */
    void updateOrder(Long id, PurOrderDTO dto);

    /**
     * 删除采购订单
     */
    void deleteOrder(Long id);

    /**
     * 提交采购订单
     */
    void submitOrder(Long id);

    /**
     * 审核采购订单
     */
    void auditOrder(Long id, Boolean approved, String auditRemark);

    /**
     * 关闭采购订单
     */
    void closeOrder(Long id);

    /**
     * 更新订单入库数量
     */
    void updateReceivedQty(Long orderId);
}
