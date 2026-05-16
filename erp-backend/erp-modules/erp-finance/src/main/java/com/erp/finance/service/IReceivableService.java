package com.erp.finance.service;

import com.erp.common.result.PageResult;
import com.erp.finance.domain.dto.ReceiptDTO;
import com.erp.finance.domain.dto.ReceiptQueryDTO;
import com.erp.finance.domain.dto.ReceivableQueryDTO;
import com.erp.finance.domain.entity.FinReceivable;
import com.erp.finance.domain.vo.AgingAnalysisVO;
import com.erp.finance.domain.vo.ReceiptDetailVO;
import com.erp.finance.domain.vo.ReceiptVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 应收账款服务接口
 */
public interface IReceivableService {

    /**
     * 分页查询应收账款
     */
    PageResult<FinReceivable> queryPage(ReceivableQueryDTO query);

    /**
     * 获取客户待收账款
     */
    List<FinReceivable> getUnreceivedByCustomer(Long customerId);

    /**
     * 根据客户名称查询应收账款
     */
    List<FinReceivable> getByCustomerName(String customerName);

    /**
     * 应收账龄分析
     */
    AgingAnalysisVO getAgingAnalysis();

    /**
     * 创建收款单
     */
    Long createReceipt(ReceiptDTO dto);

    /**
     * 分页查询收款单
     */
    PageResult<ReceiptVO> queryReceiptPage(ReceiptQueryDTO query);

    /**
     * 获取收款单详情
     */
    ReceiptDetailVO getReceiptDetail(Long id);

    /**
     * 审核收款单
     */
    void auditReceipt(Long id, Boolean approved, String auditRemark);

    /**
     * 创建应收账款
     */
    void createReceivable(Long customerId, String customerName, String billType, Long billId,
                          String billNo, LocalDate billDate, BigDecimal amount, Integer paymentDays);

    /**
     * 冲减应收账款（退货）
     */
    void reduceReceivable(Long customerId, String customerName, String billType, Long billId,
                          String billNo, LocalDate billDate, BigDecimal amount);

    /**
     * 获取客户未收款总额
     */
    BigDecimal getCustomerUnreceiveAmount(Long customerId);
}
