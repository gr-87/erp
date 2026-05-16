package com.erp.base.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.base.domain.entity.BaseWarehouse;
import org.apache.ibatis.annotations.Mapper;

/**
 * 仓库Mapper
 */
@Mapper
public interface BaseWarehouseMapper extends BaseMapper<BaseWarehouse> {
}
