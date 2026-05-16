package com.erp.purchase.service;

import com.erp.common.result.PageResult;
import com.erp.purchase.domain.dto.PurReturnDTO;
import com.erp.purchase.domain.dto.PurReturnQueryDTO;
import com.erp.purchase.domain.vo.PurReturnDetailVO;
import com.erp.purchase.domain.vo.PurReturnVO;

/**
 * 采购退货服务接口
 */
public interface IPurReturnService {

    /**
     * 分页查询采购退货
     */
    PageResult<PurReturnVO> queryPage(PurReturnQueryDTO query);

    /**
     * 获取采购退货详情
     */
    PurReturnDetailVO getDetailById(Long id);

    /**
     * 新增采购退货单
     */
    Long addReturn(PurReturnDTO dto);

    /**
     * 确认采购退货
     */
    void confirmReturn(Long id);

    /**
     * 删除采购退货单
     */
    void deleteReturn(Long id);
}
