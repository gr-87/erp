package com.erp.finance.service;

import com.erp.common.result.PageResult;
import com.erp.finance.domain.dto.PayableQueryDTO;
import com.erp.finance.domain.dto.PaymentDTO;
import com.erp.finance.domain.dto.PaymentQueryDTO;
import com.erp.finance.domain.entity.FinPayable;
import com.erp.finance.domain.vo.AgingAnalysisVO;
import com.erp.finance.domain.vo.PaymentDetailVO;
import com.erp.finance.domain.vo.PaymentVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 应付账款服务接口
 */
public interface IPayableService {

    /**
     * 分页查询应付账款
     */
    PageResult<FinPayable> queryPage(PayableQueryDTO query);

    /**
     * 获取供应商待付账款
     */
    List<FinPayable> getUnpaidBySupplier(Long supplierId);

    /**
     * 根据供应商名称查询应付账款
     */
    List<FinPayable> getBySupplierName(String supplierName);

    /**
     * 应付账龄分析
     */
    AgingAnalysisVO getAgingAnalysis();

    /**
     * 创建付款单
     */
    Long createPayment(PaymentDTO dto);

    /**
     * 分页查询付款单
     */
    PageResult<PaymentVO> queryPaymentPage(PaymentQueryDTO query);

    /**
     * 获取付款单详情
     */
    PaymentDetailVO getPaymentDetail(Long id);

    /**
     * 审核付款单
     */
    void auditPayment(Long id, Boolean approved, String auditRemark);

    /**
     * 生成应付账款（采购入库）
     */
    void createPayable(Long supplierId, String supplierName, String billType, Long billId,
                       String billNo, LocalDate billDate, BigDecimal amount, Integer paymentDays);

    /**
     * 冲减应付账款（采购退货）
     */
    void reducePayable(Long supplierId, String supplierName, String billType, Long billId,
                       String billNo, LocalDate billDate, BigDecimal amount);
}
