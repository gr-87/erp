package com.erp.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.wms.domain.entity.WmsInventoryItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 盘点明细Mapper
 */
@Mapper
public interface WmsInventoryItemMapper extends BaseMapper<WmsInventoryItem> {
}
