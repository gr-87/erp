package com.erp.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.finance.domain.entity.FinExpense;
import org.apache.ibatis.annotations.Mapper;

/**
 * 费用单Mapper
 */
@Mapper
public interface FinExpenseMapper extends BaseMapper<FinExpense> {
}
