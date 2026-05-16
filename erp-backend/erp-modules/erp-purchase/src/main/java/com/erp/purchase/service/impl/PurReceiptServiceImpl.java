package com.erp.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.base.domain.entity.BaseSupplier;
import com.erp.base.domain.entity.BaseWarehouse;
import com.erp.base.mapper.BaseSupplierMapper;
import com.erp.base.mapper.BaseWarehouseMapper;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.framework.security.SecurityUtils;
import com.erp.purchase.domain.dto.PurReceiptDTO;
import com.erp.purchase.domain.dto.PurReceiptQueryDTO;
import com.erp.purchase.domain.entity.PurOrder;
import com.erp.purchase.domain.entity.PurOrderItem;
import com.erp.purchase.domain.entity.PurReceipt;
import com.erp.purchase.domain.entity.PurReceiptItem;
import com.erp.purchase.domain.vo.PurReceiptDetailVO;
import com.erp.purchase.domain.vo.PurReceiptVO;
import com.erp.purchase.mapper.PurOrderItemMapper;
import com.erp.purchase.mapper.PurOrderMapper;
import com.erp.purchase.mapper.PurReceiptItemMapper;
import com.erp.purchase.mapper.PurReceiptMapper;
import com.erp.purchase.service.IPurOrderService;
import com.erp.purchase.service.IPurReceiptService;
import com.erp.purchase.service.IPayableService;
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
 * 采购入库服务实现
 */
@Service
public class PurReceiptServiceImpl implements IPurReceiptService {

    private final PurReceiptMapper receiptMapper;
    private final PurReceiptItemMapper receiptItemMapper;
    private final PurOrderMapper orderMapper;
    private final PurOrderItemMapper orderItemMapper;
    private final BaseWarehouseMapper warehouseMapper;
    private final BaseSupplierMapper supplierMapper;
    private final IStockService stockService;
    private final IPayableService payableService;
    private final IPurOrderService orderService;

    public PurReceiptServiceImpl(PurReceiptMapper receiptMapper,
                                 PurReceiptItemMapper receiptItemMapper,
                                 PurOrderMapper orderMapper,
                                 PurOrderItemMapper orderItemMapper,
                                 BaseWarehouseMapper warehouseMapper,
                                 BaseSupplierMapper supplierMapper,
                                 IStockService stockService,
                                 IPayableService payableService,
                                 IPurOrderService orderService) {
        this.receiptMapper = receiptMapper;
        this.receiptItemMapper = receiptItemMapper;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.warehouseMapper = warehouseMapper;
        this.supplierMapper = supplierMapper;
        this.stockService = stockService;
        this.payableService = payableService;
        this.orderService = orderService;
    }

    @Override
    public PageResult<PurReceiptVO> queryPage(PurReceiptQueryDTO query) {
        Page<PurReceipt> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<PurReceipt> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getReceiptNo()), PurReceipt::getReceiptNo, query.getReceiptNo())
               .like(StringUtils.hasText(query.getOrderNo()), PurReceipt::getOrderNo, query.getOrderNo())
               .eq(query.getSupplierId() != null, PurReceipt::getSupplierId, query.getSupplierId())
               .eq(query.getWarehouseId() != null, PurReceipt::getWarehouseId, query.getWarehouseId())
               .eq(query.getStatus() != null, PurReceipt::getStatus, query.getStatus())
               .ge(query.getStartDate() != null, PurReceipt::getReceiptDate, query.getStartDate())
               .le(query.getEndDate() != null, PurReceipt::getReceiptDate, query.getEndDate())
               .orderByDesc(PurReceipt::getCreateTime);

        Page<PurReceipt> result = receiptMapper.selectPage(page, wrapper);
        
        List<PurReceiptVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public PurReceiptDetailVO getDetailById(Long id) {
        PurReceipt receipt = receiptMapper.selectById(id);
        if (receipt == null) {
            throw new BusinessException("采购入库单不存在");
        }
        return convertToDetailVO(receipt);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addReceipt(PurReceiptDTO dto) {
        // 获取采购订单
        PurOrder order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("采购订单不存在");
        }
        if (order.getStatus() != 2 && order.getStatus() != 3) {
            throw new BusinessException("只有已审核或部分入库状态的订单可以入库");
        }
        
        // 获取仓库信息
        BaseWarehouse warehouse = warehouseMapper.selectById(dto.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }
        
        PurReceipt receipt = new PurReceipt();
        receipt.setReceiptNo(generateReceiptNo());
        receipt.setOrderId(order.getId());
        receipt.setOrderNo(order.getOrderNo());
        receipt.setSupplierId(order.getSupplierId());
        receipt.setSupplierName(order.getSupplierName());
        receipt.setWarehouseId(dto.getWarehouseId());
        receipt.setWarehouseName(warehouse.getWarehouseName());
        receipt.setReceiptDate(dto.getReceiptDate());
        receipt.setStatus(0); // 草稿
        receipt.setOperatorId(SecurityUtils.getUserId());
        receipt.setRemark(dto.getRemark());
        
        // 计算总数量和总金额
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        // 验证入库数量
        for (PurReceiptDTO.ItemDTO itemDTO : dto.getItems()) {
            if (itemDTO.getOrderItemId() != null) {
                PurOrderItem orderItem = orderItemMapper.selectById(itemDTO.getOrderItemId());
                if (orderItem != null) {
                    BigDecimal remainQty = orderItem.getOrderQty().subtract(orderItem.getReceivedQty());
                    if (itemDTO.getReceiptQty().compareTo(remainQty) > 0) {
                        throw new BusinessException("商品[" + orderItem.getGoodsName() + "]入库数量超过剩余可入库数量");
                    }
                }
            }
            totalQty = totalQty.add(itemDTO.getReceiptQty());
            BigDecimal price = itemDTO.getPrice() != null ? itemDTO.getPrice() : BigDecimal.ZERO;
            totalAmount = totalAmount.add(itemDTO.getReceiptQty().multiply(price));
        }
        
        receipt.setTotalQty(totalQty);
        receipt.setTotalAmount(totalAmount);
        
        receiptMapper.insert(receipt);
        
        // 保存明细
        saveReceiptItems(receipt.getId(), dto.getItems());
        
        return receipt.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceipt(Long id) {
        PurReceipt receipt = receiptMapper.selectById(id);
        if (receipt == null) {
            throw new BusinessException("采购入库单不存在");
        }
        if (receipt.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的入库单可以确认");
        }
        
        // 获取入库明细
        LambdaQueryWrapper<PurReceiptItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurReceiptItem::getReceiptId, id);
        List<PurReceiptItem> items = receiptItemMapper.selectList(wrapper);
        
        Long operatorId = SecurityUtils.getUserId();
        
        for (PurReceiptItem item : items) {
            // 增加库存
            stockService.increaseStock(
                    receipt.getWarehouseId(),
                    item.getGoodsId(),
                    item.getGoodsCode(),
                    item.getGoodsName(),
                    item.getReceiptQty(),
                    item.getPrice(),
                    "RECEIPT",
                    receipt.getId(),
                    receipt.getReceiptNo(),
                    operatorId
            );
            
            // 更新订单明细已入库数量
            if (item.getOrderItemId() != null) {
                PurOrderItem orderItem = orderItemMapper.selectById(item.getOrderItemId());
                if (orderItem != null) {
                    orderItem.setReceivedQty(orderItem.getReceivedQty().add(item.getReceiptQty()));
                    orderItemMapper.updateById(orderItem);
                }
            }
        }
        
        // 更新入库单状态
        receipt.setStatus(1); // 已确认
        receiptMapper.updateById(receipt);
        
        // 更新订单状态
        orderService.updateReceivedQty(receipt.getOrderId());
        
        // 生成应付账款
        BaseSupplier supplier = supplierMapper.selectById(receipt.getSupplierId());
        Integer paymentDays = supplier != null ? supplier.getPaymentDays() : 0;
        
        payableService.createPayable(
                receipt.getSupplierId(),
                receipt.getSupplierName(),
                "RECEIPT",
                receipt.getId(),
                receipt.getReceiptNo(),
                receipt.getReceiptDate(),
                receipt.getTotalAmount(),
                paymentDays
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReceipt(Long id) {
        PurReceipt receipt = receiptMapper.selectById(id);
        if (receipt == null) {
            throw new BusinessException("采购入库单不存在");
        }
        if (receipt.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的入库单可以删除");
        }
        
        // 删除明细
        LambdaQueryWrapper<PurReceiptItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(PurReceiptItem::getReceiptId, id);
        receiptItemMapper.delete(deleteWrapper);
        
        // 删除主表
        receiptMapper.deleteById(id);
    }

    /**
     * 生成入库单号
     */
    private String generateReceiptNo() {
        String prefix = "CGRK" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        LambdaQueryWrapper<PurReceipt> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(PurReceipt::getReceiptNo, prefix)
               .orderByDesc(PurReceipt::getReceiptNo)
               .last("LIMIT 1");
        PurReceipt last = receiptMapper.selectOne(wrapper);
        
        int seq = 1;
        if (last != null) {
            String lastNo = last.getReceiptNo();
            seq = Integer.parseInt(lastNo.substring(prefix.length())) + 1;
        }
        
        return prefix + String.format("%04d", seq);
    }

    /**
     * 保存入库明细
     */
    private void saveReceiptItems(Long receiptId, List<PurReceiptDTO.ItemDTO> items) {
        for (PurReceiptDTO.ItemDTO itemDTO : items) {
            PurReceiptItem item = new PurReceiptItem();
            item.setReceiptId(receiptId);
            item.setOrderItemId(itemDTO.getOrderItemId());
            item.setGoodsId(itemDTO.getGoodsId());
            
            // 从订单明细获取商品信息
            if (itemDTO.getOrderItemId() != null) {
                PurOrderItem orderItem = orderItemMapper.selectById(itemDTO.getOrderItemId());
                if (orderItem != null) {
                    item.setGoodsCode(orderItem.getGoodsCode());
                    item.setGoodsName(orderItem.getGoodsName());
                    item.setSpec(orderItem.getSpec());
                    item.setUnitName(orderItem.getUnitName());
                    item.setOrderQty(orderItem.getOrderQty());
                    item.setPrice(itemDTO.getPrice() != null ? itemDTO.getPrice() : orderItem.getPrice());
                }
            }
            
            item.setReceiptQty(itemDTO.getReceiptQty());
            item.setAmount(item.getReceiptQty().multiply(item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO));
            item.setRemark(itemDTO.getRemark());
            
            receiptItemMapper.insert(item);
        }
    }

    private PurReceiptVO convertToVO(PurReceipt receipt) {
        PurReceiptVO vo = new PurReceiptVO();
        BeanUtils.copyProperties(receipt, vo);
        vo.setStatusName(receipt.getStatus() == 0 ? "草稿" : "已确认");
        return vo;
    }

    private PurReceiptDetailVO convertToDetailVO(PurReceipt receipt) {
        PurReceiptDetailVO vo = new PurReceiptDetailVO();
        BeanUtils.copyProperties(receipt, vo);
        vo.setStatusName(receipt.getStatus() == 0 ? "草稿" : "已确认");
        
        // 获取明细
        LambdaQueryWrapper<PurReceiptItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurReceiptItem::getReceiptId, receipt.getId());
        List<PurReceiptItem> items = receiptItemMapper.selectList(wrapper);
        
        vo.setItems(items.stream().map(item -> {
            PurReceiptDetailVO.ItemVO itemVO = new PurReceiptDetailVO.ItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList()));
        
        return vo;
    }
}
