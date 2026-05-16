package com.erp.sale.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.sale.domain.entity.SaleReturnItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售退货明细Mapper
 */
@Mapper
public interface SaleReturnItemMapper extends BaseMapper<SaleReturnItem> {
}
