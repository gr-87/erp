package com.erp.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.base.domain.entity.BaseGoods;
import com.erp.base.domain.entity.BaseUnit;
import com.erp.base.domain.entity.BaseWarehouse;
import com.erp.base.mapper.BaseGoodsMapper;
import com.erp.base.mapper.BaseUnitMapper;
import com.erp.base.mapper.BaseWarehouseMapper;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.framework.security.SecurityUtils;
import com.erp.wms.domain.dto.InventoryDTO;
import com.erp.wms.domain.dto.InventoryQueryDTO;
import com.erp.wms.domain.entity.WmsInventory;
import com.erp.wms.domain.entity.WmsInventoryItem;
import com.erp.purchase.domain.entity.WmsStock;
import com.erp.wms.domain.vo.InventoryDetailVO;
import com.erp.wms.domain.vo.InventoryVO;
import com.erp.wms.mapper.WmsInventoryItemMapper;
import com.erp.wms.mapper.WmsInventoryMapper;
import com.erp.wms.service.IInventoryService;
import com.erp.wms.service.IWmsStockService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 盘点服务实现
 */
@Service
public class InventoryServiceImpl implements IInventoryService {

    private final WmsInventoryMapper inventoryMapper;
    private final WmsInventoryItemMapper inventoryItemMapper;
    private final BaseWarehouseMapper warehouseMapper;
    private final BaseGoodsMapper goodsMapper;
    private final BaseUnitMapper unitMapper;
    private final IWmsStockService stockService;

    public InventoryServiceImpl(WmsInventoryMapper inventoryMapper,
                                WmsInventoryItemMapper inventoryItemMapper,
                                BaseWarehouseMapper warehouseMapper,
                                BaseGoodsMapper goodsMapper,
                                BaseUnitMapper unitMapper,
                                IWmsStockService stockService) {
        this.inventoryMapper = inventoryMapper;
        this.inventoryItemMapper = inventoryItemMapper;
        this.warehouseMapper = warehouseMapper;
        this.goodsMapper = goodsMapper;
        this.unitMapper = unitMapper;
        this.stockService = stockService;
    }

    @Override
    public PageResult<InventoryVO> queryPage(InventoryQueryDTO query) {
        Page<WmsInventory> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<WmsInventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getInventoryNo()), 
                     WmsInventory::getInventoryNo, query.getInventoryNo())
               .eq(query.getWarehouseId() != null, WmsInventory::getWarehouseId, query.getWarehouseId())
               .eq(query.getStatus() != null, WmsInventory::getStatus, query.getStatus())
               .ge(query.getStartDate() != null, WmsInventory::getInventoryDate, query.getStartDate())
               .le(query.getEndDate() != null, WmsInventory::getInventoryDate, query.getEndDate())
               .orderByDesc(WmsInventory::getCreateTime);

        Page<WmsInventory> result = inventoryMapper.selectPage(page, wrapper);
        
        List<InventoryVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public InventoryDetailVO getDetailById(Long id) {
        WmsInventory inventory = inventoryMapper.selectById(id);
        if (inventory == null) {
            throw new BusinessException("盘点单不存在");
        }
        return convertToDetailVO(inventory);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addInventory(InventoryDTO dto) {
        BaseWarehouse warehouse = warehouseMapper.selectById(dto.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }
        
        WmsInventory inventory = new WmsInventory();
        inventory.setInventoryNo(generateInventoryNo());
        inventory.setWarehouseId(dto.getWarehouseId());
        inventory.setWarehouseName(warehouse.getWarehouseName());
        inventory.setInventoryType(dto.getInventoryType());
        inventory.setInventoryDate(dto.getInventoryDate());
        inventory.setStatus(0); // 草稿
        inventory.setOperatorId(SecurityUtils.getUserId());
        inventory.setOperatorName(SecurityUtils.getUsername());
        inventory.setRemark(dto.getRemark());
        inventory.setTotalProfitQty(BigDecimal.ZERO);
        inventory.setTotalProfitAmount(BigDecimal.ZERO);
        inventory.setTotalLossQty(BigDecimal.ZERO);
        inventory.setTotalLossAmount(BigDecimal.ZERO);
        
        inventoryMapper.insert(inventory);
        
        // 保存明细
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            saveInventoryItems(inventory.getId(), dto.getWarehouseId(), dto.getItems());
        }
        
        return inventory.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateInventory(InventoryDTO dto) {
        WmsInventory inventory = inventoryMapper.selectById(dto.getId());
        if (inventory == null) {
            throw new BusinessException("盘点单不存在");
        }
        if (inventory.getStatus() != 0 && inventory.getStatus() != 1) {
            throw new BusinessException("只有草稿或盘点中状态可以编辑");
        }
        
        inventory.setInventoryDate(dto.getInventoryDate());
        inventory.setRemark(dto.getRemark());
        
        // 删除原明细
        LambdaQueryWrapper<WmsInventoryItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(WmsInventoryItem::getInventoryId, dto.getId());
        inventoryItemMapper.delete(deleteWrapper);
        
        // 保存新明细并计算盘盈盘亏
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            saveInventoryItems(inventory.getId(), inventory.getWarehouseId(), dto.getItems());
            calculateDifference(inventory);
        }
        
        inventoryMapper.updateById(inventory);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteInventory(Long id) {
        WmsInventory inventory = inventoryMapper.selectById(id);
        if (inventory == null) {
            throw new BusinessException("盘点单不存在");
        }
        if (inventory.getStatus() != 0) {
            throw new BusinessException("只有草稿状态可以删除");
        }
        
        // 删除明细
        LambdaQueryWrapper<WmsInventoryItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(WmsInventoryItem::getInventoryId, id);
        inventoryItemMapper.delete(deleteWrapper);
        
        inventoryMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAudit(Long id) {
        WmsInventory inventory = inventoryMapper.selectById(id);
        if (inventory == null) {
            throw new BusinessException("盘点单不存在");
        }
        if (inventory.getStatus() != 0 && inventory.getStatus() != 1) {
            throw new BusinessException("只有草稿或盘点中状态可以提交审核");
        }
        
        // 计算盘盈盘亏
        calculateDifference(inventory);
        
        inventory.setStatus(2); // 待审核
        inventoryMapper.updateById(inventory);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditInventory(Long id, Boolean passed, String remark) {
        WmsInventory inventory = inventoryMapper.selectById(id);
        if (inventory == null) {
            throw new BusinessException("盘点单不存在");
        }
        if (inventory.getStatus() != 2) {
            throw new BusinessException("只有待审核状态可以审核");
        }
        
        inventory.setAuditUserId(SecurityUtils.getUserId());
        inventory.setAuditUserName(SecurityUtils.getUsername());
        inventory.setAuditTime(LocalDateTime.now());
        inventory.setAuditRemark(remark);
        
        if (passed) {
            inventory.setStatus(3); // 已审核
            // 执行库存调整
            adjustStock(inventory);
        } else {
            inventory.setStatus(0); // 驳回到草稿
        }
        
        inventoryMapper.updateById(inventory);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelInventory(Long id) {
        WmsInventory inventory = inventoryMapper.selectById(id);
        if (inventory == null) {
            throw new BusinessException("盘点单不存在");
        }
        if (inventory.getStatus() == 3 || inventory.getStatus() == 4) {
            throw new BusinessException("已审核或已取消的盘点单不能取消");
        }
        
        inventory.setStatus(4); // 已取消
        inventoryMapper.updateById(inventory);
    }

    private String generateInventoryNo() {
        String prefix = "PD" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        LambdaQueryWrapper<WmsInventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(WmsInventory::getInventoryNo, prefix)
               .orderByDesc(WmsInventory::getInventoryNo)
               .last("LIMIT 1");
        WmsInventory last = inventoryMapper.selectOne(wrapper);
        
        int seq = 1;
        if (last != null) {
            String lastNo = last.getInventoryNo();
            seq = Integer.parseInt(lastNo.substring(prefix.length())) + 1;
        }
        
        return prefix + String.format("%04d", seq);
    }

    private void saveInventoryItems(Long inventoryId, Long warehouseId, List<InventoryDTO.ItemDTO> items) {
        for (InventoryDTO.ItemDTO itemDTO : items) {
            BaseGoods goods = goodsMapper.selectById(itemDTO.getGoodsId());
            if (goods == null) continue;
            
            WmsStock stock = stockService.getStock(warehouseId, itemDTO.getGoodsId());
            BigDecimal systemQty = stock != null ? stock.getStockQty() : BigDecimal.ZERO;
            BigDecimal costPrice = stock != null && stock.getCostPrice() != null ? 
                    stock.getCostPrice() : goods.getCostPrice();
            
            WmsInventoryItem item = new WmsInventoryItem();
            item.setInventoryId(inventoryId);
            item.setGoodsId(itemDTO.getGoodsId());
            item.setGoodsCode(goods.getGoodsCode());
            item.setGoodsName(goods.getGoodsName());
            item.setSpec(goods.getSpec());
            item.setSystemQty(systemQty);
            item.setActualQty(itemDTO.getActualQty());
            item.setCostPrice(costPrice != null ? costPrice : BigDecimal.ZERO);
            item.setRemark(itemDTO.getRemark());
            
            // 获取单位名称
            if (goods.getUnitId() != null) {
                BaseUnit unit = unitMapper.selectById(goods.getUnitId());
                if (unit != null) {
                    item.setUnitName(unit.getUnitName());
                }
            }
            
            // 计算差异
            if (itemDTO.getActualQty() != null) {
                item.setDiffQty(itemDTO.getActualQty().subtract(systemQty));
                item.setDiffAmount(item.getDiffQty().multiply(item.getCostPrice()));
            }
            
            inventoryItemMapper.insert(item);
        }
    }

    private void calculateDifference(WmsInventory inventory) {
        LambdaQueryWrapper<WmsInventoryItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WmsInventoryItem::getInventoryId, inventory.getId());
        List<WmsInventoryItem> items = inventoryItemMapper.selectList(wrapper);
        
        BigDecimal totalProfitQty = BigDecimal.ZERO;
        BigDecimal totalProfitAmount = BigDecimal.ZERO;
        BigDecimal totalLossQty = BigDecimal.ZERO;
        BigDecimal totalLossAmount = BigDecimal.ZERO;
        
        for (WmsInventoryItem item : items) {
            if (item.getDiffQty() != null) {
                if (item.getDiffQty().compareTo(BigDecimal.ZERO) > 0) {
                    totalProfitQty = totalProfitQty.add(item.getDiffQty());
                    totalProfitAmount = totalProfitAmount.add(
                            item.getDiffAmount() != null ? item.getDiffAmount() : BigDecimal.ZERO);
                } else if (item.getDiffQty().compareTo(BigDecimal.ZERO) < 0) {
                    totalLossQty = totalLossQty.add(item.getDiffQty().abs());
                    totalLossAmount = totalLossAmount.add(
                            item.getDiffAmount() != null ? item.getDiffAmount().abs() : BigDecimal.ZERO);
                }
            }
        }
        
        inventory.setTotalProfitQty(totalProfitQty);
        inventory.setTotalProfitAmount(totalProfitAmount);
        inventory.setTotalLossQty(totalLossQty);
        inventory.setTotalLossAmount(totalLossAmount);
    }

    private void adjustStock(WmsInventory inventory) {
        LambdaQueryWrapper<WmsInventoryItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WmsInventoryItem::getInventoryId, inventory.getId());
        List<WmsInventoryItem> items = inventoryItemMapper.selectList(wrapper);
        
        Long operatorId = SecurityUtils.getUserId();
        
        for (WmsInventoryItem item : items) {
            if (item.getDiffQty() == null || item.getDiffQty().compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            
            if (item.getDiffQty().compareTo(BigDecimal.ZERO) > 0) {
                // 盘盈，增加库存
                stockService.increaseStock(
                        inventory.getWarehouseId(),
                        item.getGoodsId(),
                        item.getGoodsCode(),
                        item.getGoodsName(),
                        item.getDiffQty(),
                        item.getCostPrice(),
                        7, // 盘盈
                        "INVENTORY",
                        inventory.getId(),
                        inventory.getInventoryNo(),
                        operatorId
                );
            } else {
                // 盘亏，减少库存
                stockService.decreaseStock(
                        inventory.getWarehouseId(),
                        item.getGoodsId(),
                        item.getGoodsCode(),
                        item.getGoodsName(),
                        item.getDiffQty().abs(),
                        8, // 盘亏
                        "INVENTORY",
                        inventory.getId(),
                        inventory.getInventoryNo(),
                        operatorId
                );
            }
        }
    }

    private InventoryVO convertToVO(WmsInventory inventory) {
        InventoryVO vo = new InventoryVO();
        BeanUtils.copyProperties(inventory, vo);
        vo.setInventoryTypeName(inventory.getInventoryType() == 1 ? "全盘" : "抽盘");
        vo.setStatusName(getStatusName(inventory.getStatus()));
        return vo;
    }

    private InventoryDetailVO convertToDetailVO(WmsInventory inventory) {
        InventoryDetailVO vo = new InventoryDetailVO();
        BeanUtils.copyProperties(inventory, vo);
        vo.setInventoryTypeName(inventory.getInventoryType() == 1 ? "全盘" : "抽盘");
        vo.setStatusName(getStatusName(inventory.getStatus()));
        
        // 获取明细
        LambdaQueryWrapper<WmsInventoryItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WmsInventoryItem::getInventoryId, inventory.getId());
        List<WmsInventoryItem> items = inventoryItemMapper.selectList(wrapper);
        
        vo.setItems(items.stream().map(item -> {
            InventoryDetailVO.ItemVO itemVO = new InventoryDetailVO.ItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList()));
        
        return vo;
    }

    private String getStatusName(Integer status) {
        if (status == null) return "";
        return switch (status) {
            case 0 -> "草稿";
            case 1 -> "盘点中";
            case 2 -> "待审核";
            case 3 -> "已审核";
            case 4 -> "已取消";
            default -> "";
        };
    }
}
