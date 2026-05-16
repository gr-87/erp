package com.erp.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.wms.domain.entity.WmsTransferItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 调拨明细Mapper
 */
@Mapper
public interface WmsTransferItemMapper extends BaseMapper<WmsTransferItem> {
}
