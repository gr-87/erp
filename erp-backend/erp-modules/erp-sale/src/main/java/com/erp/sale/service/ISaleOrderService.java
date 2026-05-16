package com.erp.sale.service;

import com.erp.common.result.PageResult;
import com.erp.sale.domain.dto.SaleOrderDTO;
import com.erp.sale.domain.dto.SaleOrderQueryDTO;
import com.erp.sale.domain.vo.SaleOrderDetailVO;
import com.erp.sale.domain.vo.SaleOrderVO;

import java.util.List;

/**
 * 销售订单服务接口
 */
public interface ISaleOrderService {

    /**
     * 分页查询订单
     */
    PageResult<SaleOrderVO> queryPage(SaleOrderQueryDTO query);

    /**
     * 获取订单详情
     */
    SaleOrderDetailVO getDetailById(Long id);

    /**
     * 获取待发货订单
     */
    List<SaleOrderVO> getPendingDeliveryOrders();

    /**
     * 新增订单
     */
    Long addOrder(SaleOrderDTO dto);

    /**
     * 修改订单
     */
    void updateOrder(Long id, SaleOrderDTO dto);

    /**
     * 删除订单
     */
    void deleteOrder(Long id);

    /**
     * 提交订单
     */
    void submitOrder(Long id);

    /**
     * 审核订单
     */
    void auditOrder(Long id, Boolean approved, String auditRemark);

    /**
     * 关闭订单
     */
    void closeOrder(Long id);

    /**
     * 更新已发货数量
     */
    void updateDeliveredQty(Long orderId);
}
