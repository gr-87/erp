package com.erp.sale.service;

import com.erp.common.result.PageResult;
import com.erp.sale.domain.dto.SaleDeliveryDTO;
import com.erp.sale.domain.dto.SaleDeliveryQueryDTO;
import com.erp.sale.domain.vo.SaleDeliveryDetailVO;
import com.erp.sale.domain.vo.SaleDeliveryVO;

/**
 * 销售发货服务接口
 */
public interface ISaleDeliveryService {

    /**
     * 分页查询发货单
     */
    PageResult<SaleDeliveryVO> queryPage(SaleDeliveryQueryDTO query);

    /**
     * 获取发货单详情
     */
    SaleDeliveryDetailVO getDetailById(Long id);

    /**
     * 新增发货单
     */
    Long addDelivery(SaleDeliveryDTO dto);

    /**
     * 确认发货
     */
    void confirmDelivery(Long id);

    /**
     * 删除发货单
     */
    void deleteDelivery(Long id);
}
