package com.erp.sale.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.sale.domain.entity.SaleQuotation;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售报价Mapper
 */
@Mapper
public interface SaleQuotationMapper extends BaseMapper<SaleQuotation> {
}
