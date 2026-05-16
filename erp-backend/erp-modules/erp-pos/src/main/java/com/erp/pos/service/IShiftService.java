package com.erp.pos.service;

import com.erp.common.result.PageResult;
import com.erp.pos.domain.dto.ShiftDTO;
import com.erp.pos.domain.dto.ShiftQueryDTO;
import com.erp.pos.domain.vo.ShiftVO;

/**
 * 交班服务接口
 */
public interface IShiftService {

    /**
     * 分页查询交班记录
     */
    PageResult<ShiftVO> queryPage(ShiftQueryDTO query);

    /**
     * 获取交班详情
     */
    ShiftVO getById(Long id);

    /**
     * 开班
     */
    Long startShift(ShiftDTO dto);

    /**
     * 交班
     */
    void endShift(Long id, ShiftDTO dto);

    /**
     * 获取当前班次
     */
    ShiftVO getCurrentShift(Long warehouseId);
}
