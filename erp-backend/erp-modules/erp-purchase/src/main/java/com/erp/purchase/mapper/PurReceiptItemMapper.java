package com.erp.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.purchase.domain.entity.PurReceiptItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采购入库明细Mapper
 */
@Mapper
public interface PurReceiptItemMapper extends BaseMapper<PurReceiptItem> {
}
