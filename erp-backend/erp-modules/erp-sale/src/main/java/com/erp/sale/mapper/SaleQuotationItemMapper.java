package com.erp.sale.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.sale.domain.entity.SaleQuotationItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售报价明细Mapper
 */
@Mapper
public interface SaleQuotationItemMapper extends BaseMapper<SaleQuotationItem> {
}
