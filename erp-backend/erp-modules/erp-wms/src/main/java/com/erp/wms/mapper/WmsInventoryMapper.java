package com.erp.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.wms.domain.entity.WmsInventory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 盘点单Mapper
 */
@Mapper
public interface WmsInventoryMapper extends BaseMapper<WmsInventory> {
}
