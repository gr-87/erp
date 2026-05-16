package com.erp.sale.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.sale.domain.entity.SaleOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售订单Mapper
 */
@Mapper
public interface SaleOrderMapper extends BaseMapper<SaleOrder> {
}
