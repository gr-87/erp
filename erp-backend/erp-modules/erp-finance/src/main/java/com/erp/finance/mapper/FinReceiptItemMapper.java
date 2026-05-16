package com.erp.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.finance.domain.entity.FinReceiptItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 收款明细Mapper
 */
@Mapper
public interface FinReceiptItemMapper extends BaseMapper<FinReceiptItem> {
}
