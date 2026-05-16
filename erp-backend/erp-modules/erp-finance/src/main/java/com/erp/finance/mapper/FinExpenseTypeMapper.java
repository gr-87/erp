package com.erp.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.finance.domain.entity.FinExpenseType;
import org.apache.ibatis.annotations.Mapper;

/**
 * 费用类型Mapper
 */
@Mapper
public interface FinExpenseTypeMapper extends BaseMapper<FinExpenseType> {
}
