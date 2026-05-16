package com.erp.pos.service;

import com.erp.common.result.PageResult;
import com.erp.pos.domain.dto.PosSaleDTO;
import com.erp.pos.domain.dto.PosSaleQueryDTO;
import com.erp.pos.domain.vo.PosSaleDetailVO;
import com.erp.pos.domain.vo.PosSaleVO;

import java.util.List;

/**
 * 零售服务接口
 */
public interface IPosSaleService {

    /**
     * 分页查询零售单
     */
    PageResult<PosSaleVO> queryPage(PosSaleQueryDTO query);

    /**
     * 获取零售单详情
     */
    PosSaleDetailVO getDetailById(Long id);

    /**
     * 创建零售单(结算)
     */
    Long createSale(PosSaleDTO dto);

    /**
     * 挂单
     */
    Long holdSale(PosSaleDTO dto);

    /**
     * 获取挂单列表
     */
    List<PosSaleVO> getHeldSales();

    /**
     * 取消挂单
     */
    void cancelHeldSale(Long id);

    /**
     * 取单(继续结算)
     */
    Long resumeSale(Long id, PosSaleDTO dto);
}
