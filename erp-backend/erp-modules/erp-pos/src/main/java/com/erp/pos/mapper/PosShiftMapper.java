package com.erp.pos.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.pos.domain.entity.PosShift;
import org.apache.ibatis.annotations.Mapper;

/**
 * 交班记录Mapper
 */
@Mapper
public interface PosShiftMapper extends BaseMapper<PosShift> {
}
