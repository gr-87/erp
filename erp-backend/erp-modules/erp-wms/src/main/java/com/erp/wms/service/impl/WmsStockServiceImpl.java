package com.erp.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.base.domain.entity.BaseCategory;
import com.erp.base.domain.entity.BaseGoods;
import com.erp.base.domain.entity.BaseUnit;
import com.erp.base.domain.entity.BaseWarehouse;
import com.erp.base.mapper.BaseCategoryMapper;
import com.erp.base.mapper.BaseGoodsMapper;
import com.erp.base.mapper.BaseUnitMapper;
import com.erp.base.mapper.BaseWarehouseMapper;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.wms.domain.dto.StockFlowQueryDTO;
import com.erp.wms.domain.dto.StockQueryDTO;
import com.erp.purchase.domain.entity.WmsStock;
import com.erp.purchase.domain.entity.WmsStockFlow;
import com.erp.wms.domain.vo.StockFlowVO;
import com.erp.wms.domain.vo.StockVO;
import com.erp.wms.domain.vo.StockWarningVO;
import com.erp.purchase.mapper.WmsStockFlowMapper;
import com.erp.purchase.mapper.WmsStockMapper;
import com.erp.wms.service.IWmsStockService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 库存服务实现
 */
@Service
public class WmsStockServiceImpl implements IWmsStockService {

    private final WmsStockMapper stockMapper;
    private final WmsStockFlowMapper stockFlowMapper;
    private final BaseCategoryMapper categoryMapper;
    private final BaseGoodsMapper goodsMapper;
    private final BaseUnitMapper unitMapper;
    private final BaseWarehouseMapper warehouseMapper;

    public WmsStockServiceImpl(WmsStockMapper stockMapper,
                               WmsStockFlowMapper stockFlowMapper,
                               BaseCategoryMapper categoryMapper,
                               BaseGoodsMapper goodsMapper,
                               BaseUnitMapper unitMapper,
                               BaseWarehouseMapper warehouseMapper) {
        this.stockMapper = stockMapper;
        this.stockFlowMapper = stockFlowMapper;
        this.categoryMapper = categoryMapper;
        this.goodsMapper = goodsMapper;
        this.unitMapper = unitMapper;
        this.warehouseMapper = warehouseMapper;
    }

    @Override
    public PageResult<StockVO> queryPage(StockQueryDTO query) {
        Page<WmsStock> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<WmsStock> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getWarehouseId() != null, WmsStock::getWarehouseId, query.getWarehouseId());

        boolean hasGoodsCondition = query.getGoodsId() != null
                || StringUtils.hasText(query.getGoodsCode())
                || StringUtils.hasText(query.getGoodsName())
                || query.getCategoryId() != null;

        if (hasGoodsCondition) {
            LambdaQueryWrapper<BaseGoods> goodsWrapper = new LambdaQueryWrapper<>();
            Set<Long> categoryIds = collectCategoryIds(query.getCategoryId());
            goodsWrapper.eq(query.getGoodsId() != null, BaseGoods::getId, query.getGoodsId())
                    .like(StringUtils.hasText(query.getGoodsCode()), BaseGoods::getGoodsCode, query.getGoodsCode())
                    .like(StringUtils.hasText(query.getGoodsName()), BaseGoods::getGoodsName, query.getGoodsName())
                    .in(!categoryIds.isEmpty(), BaseGoods::getCategoryId, categoryIds);
            List<BaseGoods> matchedGoods = goodsMapper.selectList(goodsWrapper);
            if (matchedGoods.isEmpty()) {
                return PageResult.of(List.of(), 0L, query.getPageNum(), query.getPageSize());
            }
            wrapper.in(WmsStock::getGoodsId, matchedGoods.stream().map(BaseGoods::getId).collect(Collectors.toList()));
        }

        Page<WmsStock> result = stockMapper.selectPage(page, wrapper);
        
        // 获取商品和仓库信息
        List<Long> goodsIds = result.getRecords().stream()
                .map(WmsStock::getGoodsId).distinct().collect(Collectors.toList());
        List<Long> warehouseIds = result.getRecords().stream()
                .map(WmsStock::getWarehouseId).distinct().collect(Collectors.toList());
        
        Map<Long, BaseGoods> goodsMap = goodsIds.isEmpty() ? Map.of() :
                goodsMapper.selectBatchIds(goodsIds).stream()
                        .collect(Collectors.toMap(BaseGoods::getId, g -> g));
        Map<Long, BaseWarehouse> warehouseMap = warehouseIds.isEmpty() ? Map.of() :
                warehouseMapper.selectBatchIds(warehouseIds).stream()
                        .collect(Collectors.toMap(BaseWarehouse::getId, w -> w));

        // 获取分类和单位信息
        List<Long> categoryIdsFromGoods = goodsMap.values().stream()
                .map(BaseGoods::getCategoryId).distinct().collect(Collectors.toList());
        Map<Long, String> categoryNameMap = categoryIdsFromGoods.isEmpty() ? Map.of() :
                categoryMapper.selectBatchIds(categoryIdsFromGoods).stream()
                        .collect(Collectors.toMap(BaseCategory::getId, BaseCategory::getCategoryName));

        List<Long> unitIdsFromGoods = goodsMap.values().stream()
                .map(BaseGoods::getUnitId).distinct().collect(Collectors.toList());
        Map<Long, String> unitNameMap = unitIdsFromGoods.isEmpty() ? Map.of() :
                unitMapper.selectBatchIds(unitIdsFromGoods).stream()
                        .collect(Collectors.toMap(BaseUnit::getId, BaseUnit::getUnitName));

        List<StockVO> voList = result.getRecords().stream().map(stock -> {
            StockVO vo = new StockVO();
            BeanUtils.copyProperties(stock, vo);
            vo.setCurrentQty(stock.getStockQty()); // 手动映射字段名
            
            // 默认冗余字段填充，防止 goods 缺失导致页面空白
            vo.setGoodsCode(stock.getGoodsCode());
            vo.setGoodsName(stock.getGoodsName());

            BaseGoods goods = goodsMap.get(stock.getGoodsId());
            if (goods != null) {
                vo.setGoodsCode(goods.getGoodsCode());
                vo.setGoodsName(goods.getGoodsName());
                vo.setSpec(goods.getSpec());
                vo.setSafeStock(goods.getSafeStock());
                vo.setImageUrl(goods.getImageUrl());
                vo.setCategoryName(categoryNameMap.get(goods.getCategoryId()));
                vo.setUnitName(unitNameMap.get(goods.getUnitId()));
                vo.setWarning(stock.getStockQty().compareTo(
                        BigDecimal.valueOf(goods.getSafeStock() != null ? goods.getSafeStock() : 0)) < 0);
            }
            
            // 最终保底：如果还是没名字，或者没分类
            if (vo.getCategoryName() == null) vo.setCategoryName("未分类");
            if (vo.getUnitName() == null) vo.setUnitName("件");
            if (vo.getGoodsName() == null) vo.setGoodsName("未知商品");
            
            BaseWarehouse warehouse = warehouseMap.get(stock.getWarehouseId());
            if (warehouse != null) {
                vo.setWarehouseName(warehouse.getWarehouseName());
            }
            
            return vo;
        }).collect(Collectors.toList());
        
        // 过滤预警
        if (query.getWarning() != null && query.getWarning() == 1) {
            voList = voList.stream().filter(v -> Boolean.TRUE.equals(v.getWarning()))
                    .collect(Collectors.toList());
        }
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public List<WmsStock> getByGoodsId(Long goodsId) {
        LambdaQueryWrapper<WmsStock> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WmsStock::getGoodsId, goodsId);
        return stockMapper.selectList(wrapper);
    }

    @Override
    public List<StockWarningVO> getWarningList() {
        List<StockWarningVO> result = new ArrayList<>();
        
        // 获取所有库存
        List<WmsStock> stocks = stockMapper.selectList(null);
        
        // 获取商品和仓库信息
        List<Long> goodsIds = stocks.stream()
                .map(WmsStock::getGoodsId).distinct().collect(Collectors.toList());
        List<Long> warehouseIds = stocks.stream()
                .map(WmsStock::getWarehouseId).distinct().collect(Collectors.toList());
        
        if (goodsIds.isEmpty()) return result;
        
        Map<Long, BaseGoods> goodsMap = goodsMapper.selectBatchIds(goodsIds).stream()
                .collect(Collectors.toMap(BaseGoods::getId, g -> g));
        Map<Long, BaseWarehouse> warehouseMap = warehouseIds.isEmpty() ? Map.of() :
                warehouseMapper.selectBatchIds(warehouseIds).stream()
                        .collect(Collectors.toMap(BaseWarehouse::getId, w -> w));
        
        for (WmsStock stock : stocks) {
            BaseGoods goods = goodsMap.get(stock.getGoodsId());
            if (goods != null && goods.getSafeStock() != null && goods.getSafeStock() > 0) {
                if (stock.getStockQty().compareTo(BigDecimal.valueOf(goods.getSafeStock())) < 0) {
                    StockWarningVO vo = new StockWarningVO();
                    vo.setGoodsId(goods.getId());
                    vo.setGoodsCode(goods.getGoodsCode());
                    vo.setGoodsName(goods.getGoodsName());
                    vo.setSpec(goods.getSpec());
                    vo.setWarehouseId(stock.getWarehouseId());
                    vo.setCurrentQty(stock.getStockQty());
                    vo.setSafeStock(goods.getSafeStock());
                    vo.setShortageQty(BigDecimal.valueOf(goods.getSafeStock())
                            .subtract(stock.getStockQty()));
                    
                    BaseWarehouse warehouse = warehouseMap.get(stock.getWarehouseId());
                    if (warehouse != null) {
                        vo.setWarehouseName(warehouse.getWarehouseName());
                    }
                    
                    result.add(vo);
                }
            }
        }
        
        return result;
    }

    @Override
    public PageResult<StockFlowVO> queryFlows(StockFlowQueryDTO query) {
        Page<WmsStockFlow> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<WmsStockFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getGoodsId() != null, WmsStockFlow::getGoodsId, query.getGoodsId())
               .eq(query.getWarehouseId() != null, WmsStockFlow::getWarehouseId, query.getWarehouseId())
               .eq(query.getFlowType() != null, WmsStockFlow::getFlowType, query.getFlowType())
               .like(StringUtils.hasText(query.getBillNo()), WmsStockFlow::getBillNo, query.getBillNo())
               .ge(query.getStartDate() != null, WmsStockFlow::getCreateTime, 
                       query.getStartDate() != null ? query.getStartDate().atStartOfDay() : null)
               .le(query.getEndDate() != null, WmsStockFlow::getCreateTime,
                       query.getEndDate() != null ? query.getEndDate().plusDays(1).atStartOfDay() : null)
               .orderByDesc(WmsStockFlow::getCreateTime);

        Page<WmsStockFlow> result = stockFlowMapper.selectPage(page, wrapper);
        
        // 获取仓库信息
        List<Long> warehouseIds = result.getRecords().stream()
                .map(WmsStockFlow::getWarehouseId).distinct().collect(Collectors.toList());
        Map<Long, BaseWarehouse> warehouseMap = warehouseIds.isEmpty() ? Map.of() :
                warehouseMapper.selectBatchIds(warehouseIds).stream()
                        .collect(Collectors.toMap(BaseWarehouse::getId, w -> w));
        
        List<StockFlowVO> voList = result.getRecords().stream().map(flow -> {
            StockFlowVO vo = new StockFlowVO();
            BeanUtils.copyProperties(flow, vo);
            vo.setFlowTypeName(getFlowTypeName(flow.getFlowType()));
            
            BaseWarehouse warehouse = warehouseMap.get(flow.getWarehouseId());
            if (warehouse != null) {
                vo.setWarehouseName(warehouse.getWarehouseName());
            }
            
            return vo;
        }).collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void increaseStock(Long warehouseId, Long goodsId, String goodsCode, String goodsName,
                              BigDecimal qty, BigDecimal costPrice, Integer flowType,
                              String billType, Long billId, String billNo, Long operatorId) {
        WmsStock stock = getOrCreateStock(warehouseId, goodsId);
        BigDecimal beforeQty = stock.getStockQty();
        
        // 更新库存
        stock.setStockQty(stock.getStockQty().add(qty));
        stock.setAvailableQty(stock.getAvailableQty().add(qty));
        if (costPrice != null && costPrice.compareTo(BigDecimal.ZERO) > 0) {
            stock.setCostPrice(costPrice);
            stock.setCostAmount(stock.getStockQty().multiply(costPrice));
        }
        stock.setUpdateTime(LocalDateTime.now());
        stockMapper.updateById(stock);
        
        // 记录流水
        recordStockFlow(warehouseId, goodsId, goodsCode, goodsName, flowType, qty,
                beforeQty, stock.getStockQty(), billType, billId, billNo, operatorId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void decreaseStock(Long warehouseId, Long goodsId, String goodsCode, String goodsName,
                              BigDecimal qty, Integer flowType, String billType, Long billId,
                              String billNo, Long operatorId) {
        WmsStock stock = getStock(warehouseId, goodsId);
        if (stock == null) {
            throw new BusinessException("库存不存在");
        }
        if (stock.getAvailableQty().compareTo(qty) < 0) {
            throw new BusinessException("库存不足");
        }
        
        BigDecimal beforeQty = stock.getStockQty();
        BigDecimal afterQty = beforeQty.subtract(qty);
        int updatedRows = stockMapper.decreaseStockAtomic(warehouseId, goodsId, qty);
        if (updatedRows <= 0) {
            throw new BusinessException("库存不足");
        }
        
        // 记录流水(出库为负数)
        recordStockFlow(warehouseId, goodsId, goodsCode, goodsName, flowType, qty.negate(),
                beforeQty, afterQty, billType, billId, billNo, operatorId);
    }

    @Override
    public WmsStock getStock(Long warehouseId, Long goodsId) {
        LambdaQueryWrapper<WmsStock> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WmsStock::getWarehouseId, warehouseId)
               .eq(WmsStock::getGoodsId, goodsId);
        return stockMapper.selectOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void lockStock(Long warehouseId, Long goodsId, BigDecimal qty,
                          String billType, Long billId, String billNo, Long operatorId) {
        WmsStock stock = getStock(warehouseId, goodsId);
        if (stock == null) {
            throw new BusinessException("库存不存在");
        }
        if (stock.getAvailableQty().compareTo(qty) < 0) {
            throw new BusinessException("可用库存不足");
        }

        int updatedRows = stockMapper.lockStockAtomic(warehouseId, goodsId, qty);
        if (updatedRows <= 0) {
            throw new BusinessException("可用库存不足");
        }

        recordStockFlow(warehouseId, goodsId, stock.getGoodsCode(), stock.getGoodsName(),
                11, qty.negate(), stock.getStockQty(), stock.getStockQty(),
                billType, billId, billNo, operatorId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlockStock(Long warehouseId, Long goodsId, BigDecimal qty,
                            String billType, Long billId, String billNo, Long operatorId) {
        WmsStock stock = getStock(warehouseId, goodsId);
        if (stock == null) {
            throw new BusinessException("库存不存在");
        }

        int updatedRows = stockMapper.unlockStockAtomic(warehouseId, goodsId, qty);
        if (updatedRows <= 0) {
            throw new BusinessException("锁定库存不足");
        }

        recordStockFlow(warehouseId, goodsId, stock.getGoodsCode(), stock.getGoodsName(),
                12, qty, stock.getStockQty(), stock.getStockQty(),
                billType, billId, billNo, operatorId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void consumeLockedStock(Long warehouseId, Long goodsId, String goodsCode, String goodsName,
                                   BigDecimal qty, Integer flowType, String billType, Long billId,
                                   String billNo, Long operatorId) {
        WmsStock stock = getStock(warehouseId, goodsId);
        if (stock == null) {
            throw new BusinessException("库存不存在");
        }
        if (stock.getLockQty().compareTo(qty) < 0) {
            throw new BusinessException("锁定库存不足");
        }

        BigDecimal beforeQty = stock.getStockQty();
        BigDecimal afterQty = beforeQty.subtract(qty);
        int updatedRows = stockMapper.consumeLockedStockAtomic(warehouseId, goodsId, qty);
        if (updatedRows <= 0) {
            throw new BusinessException("锁定库存不足");
        }

        recordStockFlow(warehouseId, goodsId, goodsCode, goodsName, flowType, qty.negate(),
                beforeQty, afterQty, billType, billId, billNo, operatorId);
    }

    private WmsStock getOrCreateStock(Long warehouseId, Long goodsId) {
        WmsStock stock = getStock(warehouseId, goodsId);
        if (stock == null) {
            stock = new WmsStock();
            stock.setWarehouseId(warehouseId);
            stock.setGoodsId(goodsId);
            stock.setStockQty(BigDecimal.ZERO);
            stock.setLockQty(BigDecimal.ZERO);
            stock.setAvailableQty(BigDecimal.ZERO);
            stock.setCostPrice(BigDecimal.ZERO);
            stock.setCostAmount(BigDecimal.ZERO);
            stockMapper.insert(stock);
        }
        return stock;
    }

    private void recordStockFlow(Long warehouseId, Long goodsId, String goodsCode, String goodsName,
                                 Integer flowType, BigDecimal flowQty, BigDecimal beforeQty, BigDecimal afterQty,
                                 String billType, Long billId, String billNo, Long operatorId) {
        WmsStockFlow flow = new WmsStockFlow();
        flow.setWarehouseId(warehouseId);
        flow.setGoodsId(goodsId);
        flow.setGoodsCode(goodsCode);
        flow.setGoodsName(goodsName);
        flow.setFlowType(flowType);
        flow.setFlowQty(flowQty);
        flow.setBeforeQty(beforeQty);
        flow.setAfterQty(afterQty);
        flow.setBillType(billType);
        flow.setBillId(billId);
        flow.setBillNo(billNo);
        flow.setOperatorId(operatorId);
        
        stockFlowMapper.insert(flow);
    }

    private Set<Long> collectCategoryIds(Long categoryId) {
        if (categoryId == null) {
            return Set.of();
        }
        List<BaseCategory> categories = categoryMapper.selectList(new LambdaQueryWrapper<>());
        if (categories.isEmpty()) {
            return Set.of(categoryId);
        }

        Map<Long, List<BaseCategory>> childrenMap = categories.stream()
                .collect(Collectors.groupingBy(c -> c.getParentId() == null ? 0L : c.getParentId()));
        Set<Long> result = new HashSet<>();
        List<Long> pending = new ArrayList<>();
        pending.add(categoryId);
        while (!pending.isEmpty()) {
            Long currentId = pending.remove(pending.size() - 1);
            if (!result.add(currentId)) {
                continue;
            }
            List<BaseCategory> children = childrenMap.getOrDefault(currentId, List.of());
            for (BaseCategory child : children) {
                pending.add(child.getId());
            }
        }
        return result;
    }

    private String getFlowTypeName(Integer flowType) {
        if (flowType == null) return "";
        return switch (flowType) {
            case 1 -> "采购入库";
            case 2 -> "采购退货";
            case 3 -> "销售出库";
            case 4 -> "销售退货";
            case 5 -> "调拨入";
            case 6 -> "调拨出";
            case 7 -> "盘盈";
            case 8 -> "盘亏";
            case 11 -> "挂单锁定";
            case 12 -> "挂单释放";
            default -> "";
        };
    }
}
