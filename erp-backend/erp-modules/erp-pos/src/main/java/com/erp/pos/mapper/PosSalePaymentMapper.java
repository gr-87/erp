package com.erp.pos.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.pos.domain.entity.PosSalePayment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 零售支付记录Mapper
 */
@Mapper
public interface PosSalePaymentMapper extends BaseMapper<PosSalePayment> {
}
