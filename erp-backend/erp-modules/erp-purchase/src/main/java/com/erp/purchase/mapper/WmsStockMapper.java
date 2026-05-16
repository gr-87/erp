package com.erp.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.purchase.domain.entity.WmsStock;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Mapper;

import java.math.BigDecimal;

/**
 * 库存Mapper
 */
@Mapper
public interface WmsStockMapper extends BaseMapper<WmsStock> {

    @Update("UPDATE wms_stock " +
            "SET stock_qty = stock_qty - #{qty}, " +
            "    available_qty = available_qty - #{qty}, " +
            "    cost_amount = (stock_qty - #{qty}) * IFNULL(cost_price, 0), " +
            "    update_time = NOW() " +
            "WHERE warehouse_id = #{warehouseId} " +
            "  AND goods_id = #{goodsId} " +
            "  AND available_qty >= #{qty}")
    int decreaseStockAtomic(@Param("warehouseId") Long warehouseId,
                            @Param("goodsId") Long goodsId,
                            @Param("qty") BigDecimal qty);

    @Update("UPDATE wms_stock " +
            "SET lock_qty = lock_qty + #{qty}, " +
            "    available_qty = available_qty - #{qty}, " +
            "    update_time = NOW() " +
            "WHERE warehouse_id = #{warehouseId} " +
            "  AND goods_id = #{goodsId} " +
            "  AND available_qty >= #{qty}")
    int lockStockAtomic(@Param("warehouseId") Long warehouseId,
                        @Param("goodsId") Long goodsId,
                        @Param("qty") BigDecimal qty);

    @Update("UPDATE wms_stock " +
            "SET lock_qty = lock_qty - #{qty}, " +
            "    available_qty = available_qty + #{qty}, " +
            "    update_time = NOW() " +
            "WHERE warehouse_id = #{warehouseId} " +
            "  AND goods_id = #{goodsId} " +
            "  AND lock_qty >= #{qty}")
    int unlockStockAtomic(@Param("warehouseId") Long warehouseId,
                          @Param("goodsId") Long goodsId,
                          @Param("qty") BigDecimal qty);

    @Update("UPDATE wms_stock " +
            "SET stock_qty = stock_qty - #{qty}, " +
            "    lock_qty = lock_qty - #{qty}, " +
            "    cost_amount = (stock_qty - #{qty}) * IFNULL(cost_price, 0), " +
            "    update_time = NOW() " +
            "WHERE warehouse_id = #{warehouseId} " +
            "  AND goods_id = #{goodsId} " +
            "  AND lock_qty >= #{qty}")
    int consumeLockedStockAtomic(@Param("warehouseId") Long warehouseId,
                                 @Param("goodsId") Long goodsId,
                                 @Param("qty") BigDecimal qty);
}
