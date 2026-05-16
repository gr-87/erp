package com.erp.pos.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.pos.domain.entity.PosSaleItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 零售明细Mapper
 */
@Mapper
public interface PosSaleItemMapper extends BaseMapper<PosSaleItem> {
}
