package com.erp.purchase.service;

import com.erp.common.result.PageResult;
import com.erp.purchase.domain.dto.PurReceiptDTO;
import com.erp.purchase.domain.dto.PurReceiptQueryDTO;
import com.erp.purchase.domain.vo.PurReceiptDetailVO;
import com.erp.purchase.domain.vo.PurReceiptVO;

/**
 * 采购入库服务接口
 */
public interface IPurReceiptService {

    /**
     * 分页查询采购入库
     */
    PageResult<PurReceiptVO> queryPage(PurReceiptQueryDTO query);

    /**
     * 获取采购入库详情
     */
    PurReceiptDetailVO getDetailById(Long id);

    /**
     * 新增采购入库单
     */
    Long addReceipt(PurReceiptDTO dto);

    /**
     * 确认采购入库
     */
    void confirmReceipt(Long id);

    /**
     * 删除采购入库单
     */
    void deleteReceipt(Long id);
}
