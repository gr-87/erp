package com.erp.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.purchase.domain.entity.PurReturnItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采购退货明细Mapper
 */
@Mapper
public interface PurReturnItemMapper extends BaseMapper<PurReturnItem> {
}
