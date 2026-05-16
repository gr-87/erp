package com.erp.sale.service;

import com.erp.common.result.PageResult;
import com.erp.sale.domain.dto.SaleReturnDTO;
import com.erp.sale.domain.dto.SaleReturnQueryDTO;
import com.erp.sale.domain.vo.SaleReturnDetailVO;
import com.erp.sale.domain.vo.SaleReturnVO;

/**
 * 销售退货服务接口
 */
public interface ISaleReturnService {

    /**
     * 分页查询退货单
     */
    PageResult<SaleReturnVO> queryPage(SaleReturnQueryDTO query);

    /**
     * 获取退货单详情
     */
    SaleReturnDetailVO getDetailById(Long id);

    /**
     * 新增退货单
     */
    Long addReturn(SaleReturnDTO dto);

    /**
     * 确认退货
     */
    void confirmReturn(Long id);

    /**
     * 删除退货单
     */
    void deleteReturn(Long id);
}
