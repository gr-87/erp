package com.erp.purchase.service;

import java.math.BigDecimal;

/**
 * 库存服务接口
 */
public interface IStockService {

    /**
     * 增加库存（采购入库）
     * @param warehouseId 仓库ID
     * @param goodsId 商品ID
     * @param goodsCode 商品编码
     * @param goodsName 商品名称
     * @param qty 数量
     * @param price 单价
     * @param billType 单据类型
     * @param billId 单据ID
     * @param billNo 单据号
     * @param operatorId 操作人ID
     */
    void increaseStock(Long warehouseId, Long goodsId, String goodsCode, String goodsName,
                       BigDecimal qty, BigDecimal price, String billType, Long billId, 
                       String billNo, Long operatorId);

    /**
     * 减少库存（采购退货）
     */
    void decreaseStock(Long warehouseId, Long goodsId, String goodsCode, String goodsName,
                       BigDecimal qty, BigDecimal price, String billType, Long billId, 
                       String billNo, Long operatorId);

    /**
     * 检查库存是否充足
     */
    boolean checkStock(Long warehouseId, Long goodsId, BigDecimal qty);
}
