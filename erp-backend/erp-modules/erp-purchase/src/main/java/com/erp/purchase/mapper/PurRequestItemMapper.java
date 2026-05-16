package com.erp.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.purchase.domain.entity.PurRequestItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采购申请明细Mapper
 */
@Mapper
public interface PurRequestItemMapper extends BaseMapper<PurRequestItem> {
}
