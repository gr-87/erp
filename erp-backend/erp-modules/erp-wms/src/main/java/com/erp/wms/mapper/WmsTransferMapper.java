package com.erp.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.wms.domain.entity.WmsTransfer;
import org.apache.ibatis.annotations.Mapper;

/**
 * 调拨单Mapper
 */
@Mapper
public interface WmsTransferMapper extends BaseMapper<WmsTransfer> {
}
