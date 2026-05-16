package com.erp.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.purchase.domain.entity.PurOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采购订单Mapper
 */
@Mapper
public interface PurOrderMapper extends BaseMapper<PurOrder> {
}
