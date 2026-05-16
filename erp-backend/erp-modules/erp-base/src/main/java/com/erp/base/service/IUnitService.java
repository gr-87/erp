package com.erp.base.service;

import com.erp.base.domain.dto.UnitDTO;
import com.erp.base.domain.vo.UnitVO;

import java.util.List;

/**
 * 计量单位服务接口
 */
public interface IUnitService {

    /**
     * 获取所有单位列表
     */
    List<UnitVO> listAll();

    /**
     * 新增单位
     */
    Long addUnit(UnitDTO dto);

    /**
     * 修改单位
     */
    void updateUnit(Long id, UnitDTO dto);

    /**
     * 删除单位
     */
    void deleteUnit(Long id);
}
