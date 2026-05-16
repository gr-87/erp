package com.erp.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.finance.domain.entity.FinPayable;
import org.apache.ibatis.annotations.Mapper;

/**
 * 应付账款Mapper
 */
@Mapper
public interface FinPayableMapper extends BaseMapper<FinPayable> {
}
