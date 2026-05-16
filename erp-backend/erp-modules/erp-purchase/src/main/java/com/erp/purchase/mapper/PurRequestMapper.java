package com.erp.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.purchase.domain.entity.PurRequest;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采购申请Mapper
 */
@Mapper
public interface PurRequestMapper extends BaseMapper<PurRequest> {
}
