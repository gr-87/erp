package com.erp.wms.service;

import com.erp.common.result.PageResult;
import com.erp.wms.domain.dto.StockFlowQueryDTO;
import com.erp.wms.domain.dto.StockQueryDTO;
import com.erp.purchase.domain.entity.WmsStock;
import com.erp.wms.domain.vo.StockFlowVO;
import com.erp.wms.domain.vo.StockVO;
import com.erp.wms.domain.vo.StockWarningVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 库存服务接口
 */
public interface IWmsStockService {

    /**
     * 分页查询库存
     */
    PageResult<StockVO> queryPage(StockQueryDTO query);

    /**
     * 获取商品各仓库库存
     */
    List<WmsStock> getByGoodsId(Long goodsId);

    /**
     * 获取库存预警列表
     */
    List<StockWarningVO> getWarningList();

    /**
     * 分页查询库存流水
     */
    PageResult<StockFlowVO> queryFlows(StockFlowQueryDTO query);

    /**
     * 增加库存
     * @param flowType 流水类型(1采购入库 2采购退货 3销售出库 4销售退货 5调拨入 6调拨出 7盘盈 8盘亏)
     */
    void increaseStock(Long warehouseId, Long goodsId, String goodsCode, String goodsName,
                       BigDecimal qty, BigDecimal costPrice, Integer flowType,
                       String billType, Long billId, String billNo, Long operatorId);

    /**
     * 减少库存
     * @param flowType 流水类型(1采购入库 2采购退货 3销售出库 4销售退货 5调拨入 6调拨出 7盘盈 8盘亏)
     */
    void decreaseStock(Long warehouseId, Long goodsId, String goodsCode, String goodsName,
                       BigDecimal qty, Integer flowType, String billType, Long billId,
                       String billNo, Long operatorId);

    /**
     * 获取库存
     */
    WmsStock getStock(Long warehouseId, Long goodsId);

    /**
     * 锁定库存
     */
    void lockStock(Long warehouseId, Long goodsId, BigDecimal qty,
                   String billType, Long billId, String billNo, Long operatorId);

    /**
     * 解锁库存
     */
    void unlockStock(Long warehouseId, Long goodsId, BigDecimal qty,
                     String billType, Long billId, String billNo, Long operatorId);

    /**
     * 消耗已锁定库存（挂单结算）
     */
    void consumeLockedStock(Long warehouseId, Long goodsId, String goodsCode, String goodsName,
                            BigDecimal qty, Integer flowType, String billType, Long billId,
                            String billNo, Long operatorId);
}
