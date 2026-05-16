package com.erp.sale.service;

import java.math.BigDecimal;

/**
 * 销售库存服务接口
 */
public interface ISaleStockService {

    /**
     * 减少库存（发货出库）
     */
    void decreaseStock(Long warehouseId, Long goodsId, String goodsCode, String goodsName,
                       BigDecimal qty, BigDecimal price, String billType, Long billId,
                       String billNo, Long operatorId);

    /**
     * 增加库存（退货入库）
     */
    void increaseStock(Long warehouseId, Long goodsId, String goodsCode, String goodsName,
                       BigDecimal qty, BigDecimal price, String billType, Long billId,
                       String billNo, Long operatorId);

    /**
     * 检查库存是否充足
     */
    boolean checkStock(Long warehouseId, Long goodsId, BigDecimal qty);
}
