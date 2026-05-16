package com.erp.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.finance.domain.entity.FinPaymentItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 付款明细Mapper
 */
@Mapper
public interface FinPaymentItemMapper extends BaseMapper<FinPaymentItem> {
}
