package com.erp.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.purchase.domain.entity.PurOrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采购订单明细Mapper
 */
@Mapper
public interface PurOrderItemMapper extends BaseMapper<PurOrderItem> {
}
