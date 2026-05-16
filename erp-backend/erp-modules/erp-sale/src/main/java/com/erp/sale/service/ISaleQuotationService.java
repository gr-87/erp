package com.erp.sale.service;

import com.erp.common.result.PageResult;
import com.erp.sale.domain.dto.SaleQuotationDTO;
import com.erp.sale.domain.dto.SaleQuotationQueryDTO;
import com.erp.sale.domain.vo.SaleQuotationDetailVO;
import com.erp.sale.domain.vo.SaleQuotationVO;

/**
 * 销售报价服务接口
 */
public interface ISaleQuotationService {

    /**
     * 分页查询报价单
     */
    PageResult<SaleQuotationVO> queryPage(SaleQuotationQueryDTO query);

    /**
     * 获取报价单详情
     */
    SaleQuotationDetailVO getDetailById(Long id);

    /**
     * 新增报价单
     */
    Long addQuotation(SaleQuotationDTO dto);

    /**
     * 修改报价单
     */
    void updateQuotation(Long id, SaleQuotationDTO dto);

    /**
     * 删除报价单
     */
    void deleteQuotation(Long id);

    /**
     * 发送报价单
     */
    void sendQuotation(Long id);

    /**
     * 确认报价单
     */
    void confirmQuotation(Long id);

    /**
     * 报价单转订单
     */
    Long toOrder(Long id);
}
