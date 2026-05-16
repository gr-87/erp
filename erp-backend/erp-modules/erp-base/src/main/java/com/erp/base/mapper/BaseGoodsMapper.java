package com.erp.base.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.base.domain.entity.BaseGoods;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品Mapper
 */
@Mapper
public interface BaseGoodsMapper extends BaseMapper<BaseGoods> {
}
