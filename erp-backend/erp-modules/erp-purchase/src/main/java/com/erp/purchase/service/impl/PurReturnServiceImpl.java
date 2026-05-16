package com.erp.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.base.domain.entity.BaseGoods;
import com.erp.base.domain.entity.BaseSupplier;
import com.erp.base.domain.entity.BaseUnit;
import com.erp.base.domain.entity.BaseWarehouse;
import com.erp.base.mapper.BaseGoodsMapper;
import com.erp.base.mapper.BaseSupplierMapper;
import com.erp.base.mapper.BaseUnitMapper;
import com.erp.base.mapper.BaseWarehouseMapper;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.framework.security.SecurityUtils;
import com.erp.purchase.domain.dto.PurReturnDTO;
import com.erp.purchase.domain.dto.PurReturnQueryDTO;
import com.erp.purchase.domain.entity.PurReturn;
import com.erp.purchase.domain.entity.PurReturnItem;
import com.erp.purchase.domain.vo.PurReturnDetailVO;
import com.erp.purchase.domain.vo.PurReturnVO;
import com.erp.purchase.mapper.PurReturnItemMapper;
import com.erp.purchase.mapper.PurReturnMapper;
import com.erp.purchase.service.IPayableService;
import com.erp.purchase.service.IPurReturnService;
import com.erp.purchase.service.IStockService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 采购退货服务实现
 */
@Service
public class PurReturnServiceImpl implements IPurReturnService {

    private final PurReturnMapper returnMapper;
    private final PurReturnItemMapper returnItemMapper;
    private final BaseGoodsMapper goodsMapper;
    private final BaseUnitMapper unitMapper;
    private final BaseSupplierMapper supplierMapper;
    private final BaseWarehouseMapper warehouseMapper;
    private final IStockService stockService;
    private final IPayableService payableService;

    public PurReturnServiceImpl(PurReturnMapper returnMapper,
                                PurReturnItemMapper returnItemMapper,
                                BaseGoodsMapper goodsMapper,
                                BaseUnitMapper unitMapper,
                                BaseSupplierMapper supplierMapper,
                                BaseWarehouseMapper warehouseMapper,
                                IStockService stockService,
                                IPayableService payableService) {
        this.returnMapper = returnMapper;
        this.returnItemMapper = returnItemMapper;
        this.goodsMapper = goodsMapper;
        this.unitMapper = unitMapper;
        this.supplierMapper = supplierMapper;
        this.warehouseMapper = warehouseMapper;
        this.stockService = stockService;
        this.payableService = payableService;
    }

    @Override
    public PageResult<PurReturnVO> queryPage(PurReturnQueryDTO query) {
        Page<PurReturn> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<PurReturn> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getReturnNo()), PurReturn::getReturnNo, query.getReturnNo())
               .eq(query.getSupplierId() != null, PurReturn::getSupplierId, query.getSupplierId())
               .eq(query.getWarehouseId() != null, PurReturn::getWarehouseId, query.getWarehouseId())
               .eq(query.getStatus() != null, PurReturn::getStatus, query.getStatus())
               .ge(query.getStartDate() != null, PurReturn::getReturnDate, query.getStartDate())
               .le(query.getEndDate() != null, PurReturn::getReturnDate, query.getEndDate())
               .orderByDesc(PurReturn::getCreateTime);

        Page<PurReturn> result = returnMapper.selectPage(page, wrapper);
        
        List<PurReturnVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public PurReturnDetailVO getDetailById(Long id) {
        PurReturn purReturn = returnMapper.selectById(id);
        if (purReturn == null) {
            throw new BusinessException("采购退货单不存在");
        }
        return convertToDetailVO(purReturn);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addReturn(PurReturnDTO dto) {
        // 获取供应商信息
        BaseSupplier supplier = supplierMapper.selectById(dto.getSupplierId());
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }
        
        // 获取仓库信息
        BaseWarehouse warehouse = warehouseMapper.selectById(dto.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }
        
        PurReturn purReturn = new PurReturn();
        purReturn.setReturnNo(generateReturnNo());
        purReturn.setReceiptId(dto.getReceiptId());
        purReturn.setSupplierId(dto.getSupplierId());
        purReturn.setSupplierName(supplier.getSupplierName());
        purReturn.setWarehouseId(dto.getWarehouseId());
        purReturn.setWarehouseName(warehouse.getWarehouseName());
        purReturn.setReturnDate(dto.getReturnDate());
        purReturn.setReturnReason(dto.getReturnReason());
        purReturn.setStatus(0); // 草稿
        purReturn.setOperatorId(SecurityUtils.getUserId());
        purReturn.setRemark(dto.getRemark());
        
        // 计算总数量和总金额
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (PurReturnDTO.ItemDTO itemDTO : dto.getItems()) {
            // 检查库存是否充足
            if (!stockService.checkStock(dto.getWarehouseId(), itemDTO.getGoodsId(), itemDTO.getReturnQty())) {
                BaseGoods goods = goodsMapper.selectById(itemDTO.getGoodsId());
                String goodsName = goods != null ? goods.getGoodsName() : String.valueOf(itemDTO.getGoodsId());
                throw new BusinessException("商品[" + goodsName + "]库存不足");
            }
            
            totalQty = totalQty.add(itemDTO.getReturnQty());
            BigDecimal price = itemDTO.getPrice() != null ? itemDTO.getPrice() : BigDecimal.ZERO;
            totalAmount = totalAmount.add(itemDTO.getReturnQty().multiply(price));
        }
        
        purReturn.setTotalQty(totalQty);
        purReturn.setTotalAmount(totalAmount);
        
        returnMapper.insert(purReturn);
        
        // 保存明细
        saveReturnItems(purReturn.getId(), dto.getItems());
        
        return purReturn.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReturn(Long id) {
        PurReturn purReturn = returnMapper.selectById(id);
        if (purReturn == null) {
            throw new BusinessException("采购退货单不存在");
        }
        if (purReturn.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的退货单可以确认");
        }
        
        // 获取退货明细
        LambdaQueryWrapper<PurReturnItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurReturnItem::getReturnId, id);
        List<PurReturnItem> items = returnItemMapper.selectList(wrapper);
        
        Long operatorId = SecurityUtils.getUserId();
        
        for (PurReturnItem item : items) {
            // 减少库存
            stockService.decreaseStock(
                    purReturn.getWarehouseId(),
                    item.getGoodsId(),
                    item.getGoodsCode(),
                    item.getGoodsName(),
                    item.getReturnQty(),
                    item.getPrice(),
                    "RETURN",
                    purReturn.getId(),
                    purReturn.getReturnNo(),
                    operatorId
            );
        }
        
        // 更新退货单状态
        purReturn.setStatus(1); // 已确认
        returnMapper.updateById(purReturn);
        
        // 冲减应付账款
        payableService.reducePayable(
                purReturn.getSupplierId(),
                purReturn.getSupplierName(),
                "RETURN",
                purReturn.getId(),
                purReturn.getReturnNo(),
                purReturn.getReturnDate(),
                purReturn.getTotalAmount()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReturn(Long id) {
        PurReturn purReturn = returnMapper.selectById(id);
        if (purReturn == null) {
            throw new BusinessException("采购退货单不存在");
        }
        if (purReturn.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的退货单可以删除");
        }
        
        // 删除明细
        LambdaQueryWrapper<PurReturnItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(PurReturnItem::getReturnId, id);
        returnItemMapper.delete(deleteWrapper);
        
        // 删除主表
        returnMapper.deleteById(id);
    }

    /**
     * 生成退货单号
     */
    private String generateReturnNo() {
        String prefix = "CGTH" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        LambdaQueryWrapper<PurReturn> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(PurReturn::getReturnNo, prefix)
               .orderByDesc(PurReturn::getReturnNo)
               .last("LIMIT 1");
        PurReturn last = returnMapper.selectOne(wrapper);
        
        int seq = 1;
        if (last != null) {
            String lastNo = last.getReturnNo();
            seq = Integer.parseInt(lastNo.substring(prefix.length())) + 1;
        }
        
        return prefix + String.format("%04d", seq);
    }

    /**
     * 保存退货明细
     */
    private void saveReturnItems(Long returnId, List<PurReturnDTO.ItemDTO> items) {
        for (PurReturnDTO.ItemDTO itemDTO : items) {
            BaseGoods goods = goodsMapper.selectById(itemDTO.getGoodsId());
            if (goods == null) {
                throw new BusinessException("商品不存在：" + itemDTO.getGoodsId());
            }
            
            PurReturnItem item = new PurReturnItem();
            item.setReturnId(returnId);
            item.setGoodsId(goods.getId());
            item.setGoodsCode(goods.getGoodsCode());
            item.setGoodsName(goods.getGoodsName());
            item.setSpec(goods.getSpec());
            
            // 获取单位名称
            if (goods.getUnitId() != null) {
                BaseUnit unit = unitMapper.selectById(goods.getUnitId());
                if (unit != null) {
                    item.setUnitName(unit.getUnitName());
                }
            }
            
            item.setReturnQty(itemDTO.getReturnQty());
            item.setPrice(itemDTO.getPrice() != null ? itemDTO.getPrice() : goods.getCostPrice());
            item.setAmount(item.getReturnQty().multiply(item.getPrice()));
            item.setReturnReason(itemDTO.getReturnReason());
            
            returnItemMapper.insert(item);
        }
    }

    private PurReturnVO convertToVO(PurReturn purReturn) {
        PurReturnVO vo = new PurReturnVO();
        BeanUtils.copyProperties(purReturn, vo);
        vo.setStatusName(purReturn.getStatus() == 0 ? "草稿" : "已确认");
        return vo;
    }

    private PurReturnDetailVO convertToDetailVO(PurReturn purReturn) {
        PurReturnDetailVO vo = new PurReturnDetailVO();
        BeanUtils.copyProperties(purReturn, vo);
        vo.setStatusName(purReturn.getStatus() == 0 ? "草稿" : "已确认");
        
        // 获取明细
        LambdaQueryWrapper<PurReturnItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurReturnItem::getReturnId, purReturn.getId());
        List<PurReturnItem> items = returnItemMapper.selectList(wrapper);
        
        vo.setItems(items.stream().map(item -> {
            PurReturnDetailVO.ItemVO itemVO = new PurReturnDetailVO.ItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList()));
        
        return vo;
    }
}
