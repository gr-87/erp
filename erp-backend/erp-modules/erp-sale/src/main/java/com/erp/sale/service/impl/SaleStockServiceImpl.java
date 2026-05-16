package com.erp.sale.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.erp.common.exception.BusinessException;
import com.erp.purchase.domain.entity.WmsStock;
import com.erp.purchase.domain.entity.WmsStockFlow;
import com.erp.purchase.mapper.WmsStockFlowMapper;
import com.erp.purchase.mapper.WmsStockMapper;
import com.erp.sale.service.ISaleStockService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 销售库存服务实现
 */
@Service
public class SaleStockServiceImpl implements ISaleStockService {

    private final WmsStockMapper stockMapper;
    private final WmsStockFlowMapper stockFlowMapper;

    public SaleStockServiceImpl(WmsStockMapper stockMapper, WmsStockFlowMapper stockFlowMapper) {
        this.stockMapper = stockMapper;
        this.stockFlowMapper = stockFlowMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void decreaseStock(Long warehouseId, Long goodsId, String goodsCode, String goodsName,
                              BigDecimal qty, BigDecimal price, String billType, Long billId,
                              String billNo, Long operatorId) {
        // 查询库存记录
        WmsStock stock = getStock(warehouseId, goodsId);
        if (stock == null) {
            throw new BusinessException("库存记录不存在，商品：" + goodsName);
        }
        
        if (stock.getAvailableQty().compareTo(qty) < 0) {
            throw new BusinessException("库存不足，商品：" + goodsName + "，当前可用库存：" + stock.getAvailableQty());
        }
        
        BigDecimal beforeQty = stock.getStockQty();
        BigDecimal afterQty = beforeQty.subtract(qty);
        
        // 更新库存
        BigDecimal totalCost = stock.getCostAmount().subtract(qty.multiply(stock.getCostPrice()));
        stock.setStockQty(afterQty);
        stock.setAvailableQty(afterQty.subtract(stock.getLockQty()));
        stock.setCostAmount(totalCost.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : totalCost);
        stockMapper.updateById(stock);
        
        // 记录库存流水
        WmsStockFlow flow = new WmsStockFlow();
        flow.setWarehouseId(warehouseId);
        flow.setGoodsId(goodsId);
        flow.setGoodsCode(goodsCode);
        flow.setGoodsName(goodsName);
        flow.setFlowType(3); // 销售出库
        flow.setFlowQty(qty.negate());
        flow.setBeforeQty(beforeQty);
        flow.setAfterQty(afterQty);
        flow.setBillType(billType);
        flow.setBillId(billId);
        flow.setBillNo(billNo);
        flow.setOperatorId(operatorId);
        stockFlowMapper.insert(flow);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void increaseStock(Long warehouseId, Long goodsId, String goodsCode, String goodsName,
                              BigDecimal qty, BigDecimal price, String billType, Long billId,
                              String billNo, Long operatorId) {
        // 查询或创建库存记录
        WmsStock stock = getOrCreateStock(warehouseId, goodsId, goodsCode, goodsName);
        
        BigDecimal beforeQty = stock.getStockQty();
        BigDecimal afterQty = beforeQty.add(qty);
        
        // 计算新的成本价（加权平均）
        BigDecimal totalCost = stock.getCostAmount().add(qty.multiply(price));
        BigDecimal newCostPrice = afterQty.compareTo(BigDecimal.ZERO) > 0 
                ? totalCost.divide(afterQty, 2, RoundingMode.HALF_UP) 
                : BigDecimal.ZERO;
        
        // 更新库存
        stock.setStockQty(afterQty);
        stock.setAvailableQty(afterQty.subtract(stock.getLockQty()));
        stock.setCostPrice(newCostPrice);
        stock.setCostAmount(totalCost);
        stockMapper.updateById(stock);
        
        // 记录库存流水
        WmsStockFlow flow = new WmsStockFlow();
        flow.setWarehouseId(warehouseId);
        flow.setGoodsId(goodsId);
        flow.setGoodsCode(goodsCode);
        flow.setGoodsName(goodsName);
        flow.setFlowType(4); // 销售退货入库
        flow.setFlowQty(qty);
        flow.setBeforeQty(beforeQty);
        flow.setAfterQty(afterQty);
        flow.setBillType(billType);
        flow.setBillId(billId);
        flow.setBillNo(billNo);
        flow.setOperatorId(operatorId);
        stockFlowMapper.insert(flow);
    }

    @Override
    public boolean checkStock(Long warehouseId, Long goodsId, BigDecimal qty) {
        WmsStock stock = getStock(warehouseId, goodsId);
        if (stock == null) {
            return false;
        }
        return stock.getAvailableQty().compareTo(qty) >= 0;
    }

    private WmsStock getStock(Long warehouseId, Long goodsId) {
        LambdaQueryWrapper<WmsStock> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WmsStock::getWarehouseId, warehouseId)
               .eq(WmsStock::getGoodsId, goodsId);
        return stockMapper.selectOne(wrapper);
    }

    private WmsStock getOrCreateStock(Long warehouseId, Long goodsId, String goodsCode, String goodsName) {
        WmsStock stock = getStock(warehouseId, goodsId);
        if (stock == null) {
            stock = new WmsStock();
            stock.setWarehouseId(warehouseId);
            stock.setGoodsId(goodsId);
            stock.setGoodsCode(goodsCode);
            stock.setGoodsName(goodsName);
            stock.setStockQty(BigDecimal.ZERO);
            stock.setLockQty(BigDecimal.ZERO);
            stock.setAvailableQty(BigDecimal.ZERO);
            stock.setCostPrice(BigDecimal.ZERO);
            stock.setCostAmount(BigDecimal.ZERO);
            stockMapper.insert(stock);
        }
        return stock;
    }
}
