package com.erp.wms.service;

import com.erp.common.result.PageResult;
import com.erp.wms.domain.dto.TransferDTO;
import com.erp.wms.domain.dto.TransferQueryDTO;
import com.erp.wms.domain.vo.TransferDetailVO;
import com.erp.wms.domain.vo.TransferVO;

/**
 * 调拨服务接口
 */
public interface ITransferService {

    /**
     * 分页查询调拨单
     */
    PageResult<TransferVO> queryPage(TransferQueryDTO query);

    /**
     * 获取调拨单详情
     */
    TransferDetailVO getDetailById(Long id);

    /**
     * 新增调拨单
     */
    Long addTransfer(TransferDTO dto);

    /**
     * 编辑调拨单
     */
    void updateTransfer(TransferDTO dto);

    /**
     * 删除调拨单
     */
    void deleteTransfer(Long id);

    /**
     * 提交审核
     */
    void submitAudit(Long id);

    /**
     * 审核调拨单
     */
    void auditTransfer(Long id, Boolean passed, String remark);

    /**
     * 调出确认
     */
    void confirmOut(Long id);

    /**
     * 调入确认
     */
    void confirmIn(Long id);

    /**
     * 取消调拨单
     */
    void cancelTransfer(Long id);
}
