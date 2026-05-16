package com.erp.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.purchase.domain.entity.PurReceipt;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采购入库Mapper
 */
@Mapper
public interface PurReceiptMapper extends BaseMapper<PurReceipt> {
}
