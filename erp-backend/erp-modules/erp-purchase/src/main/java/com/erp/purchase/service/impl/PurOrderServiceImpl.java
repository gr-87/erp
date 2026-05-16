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
import com.erp.purchase.domain.dto.PurOrderDTO;
import com.erp.purchase.domain.dto.PurOrderQueryDTO;
import com.erp.purchase.domain.entity.PurOrder;
import com.erp.purchase.domain.entity.PurOrderItem;
import com.erp.purchase.domain.vo.PurOrderDetailVO;
import com.erp.purchase.domain.vo.PurOrderVO;
import com.erp.purchase.mapper.PurOrderItemMapper;
import com.erp.purchase.mapper.PurOrderMapper;
import com.erp.purchase.service.IPurOrderService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 采购订单服务实现
 */
@Service
public class PurOrderServiceImpl implements IPurOrderService {

    private final PurOrderMapper orderMapper;
    private final PurOrderItemMapper orderItemMapper;
    private final BaseGoodsMapper goodsMapper;
    private final BaseUnitMapper unitMapper;
    private final BaseSupplierMapper supplierMapper;
    private final BaseWarehouseMapper warehouseMapper;

    public PurOrderServiceImpl(PurOrderMapper orderMapper,
                               PurOrderItemMapper orderItemMapper,
                               BaseGoodsMapper goodsMapper,
                               BaseUnitMapper unitMapper,
                               BaseSupplierMapper supplierMapper,
                               BaseWarehouseMapper warehouseMapper) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.goodsMapper = goodsMapper;
        this.unitMapper = unitMapper;
        this.supplierMapper = supplierMapper;
        this.warehouseMapper = warehouseMapper;
    }

    @Override
    public PageResult<PurOrderVO> queryPage(PurOrderQueryDTO query) {
        Page<PurOrder> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<PurOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getOrderNo()), PurOrder::getOrderNo, query.getOrderNo())
               .eq(query.getSupplierId() != null, PurOrder::getSupplierId, query.getSupplierId())
               .eq(query.getStatus() != null, PurOrder::getStatus, query.getStatus())
               .ge(query.getStartDate() != null, PurOrder::getOrderDate, query.getStartDate())
               .le(query.getEndDate() != null, PurOrder::getOrderDate, query.getEndDate())
               .orderByDesc(PurOrder::getCreateTime);

        Page<PurOrder> result = orderMapper.selectPage(page, wrapper);
        
        List<PurOrderVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public PurOrderDetailVO getDetailById(Long id) {
        PurOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("采购订单不存在");
        }
        return convertToDetailVO(order);
    }

    @Override
    public List<PurOrderVO> getPendingReceiptOrders() {
        // 获取已审核和部分入库的订单
        LambdaQueryWrapper<PurOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(PurOrder::getStatus, Arrays.asList(2, 3)) // 已审核、部分入库
               .orderByDesc(PurOrder::getCreateTime);
        
        List<PurOrder> orders = orderMapper.selectList(wrapper);
        return orders.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addOrder(PurOrderDTO dto) {
        // 获取供应商信息
        BaseSupplier supplier = supplierMapper.selectById(dto.getSupplierId());
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }
        
        PurOrder order = new PurOrder();
        order.setOrderNo(generateOrderNo());
        order.setSupplierId(dto.getSupplierId());
        order.setSupplierName(supplier.getSupplierName());
        order.setOrderDate(dto.getOrderDate());
        order.setExpectDate(dto.getExpectDate());
        order.setWarehouseId(dto.getWarehouseId());
        order.setDiscountAmount(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO);
        order.setStatus(0); // 草稿
        order.setOperatorId(SecurityUtils.getUserId());
        order.setPaidAmount(BigDecimal.ZERO);
        order.setRemark(dto.getRemark());
        
        // 计算总数量和总金额
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (PurOrderDTO.ItemDTO item : dto.getItems()) {
            totalQty = totalQty.add(item.getOrderQty());
            BigDecimal amount = item.getOrderQty().multiply(item.getPrice());
            totalAmount = totalAmount.add(amount);
        }
        order.setTotalQty(totalQty);
        order.setTotalAmount(totalAmount);
        order.setPayableAmount(totalAmount.subtract(order.getDiscountAmount()));
        
        orderMapper.insert(order);
        
        // 保存明细
        saveOrderItems(order.getId(), dto.getItems());
        
        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrder(Long id, PurOrderDTO dto) {
        PurOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("采购订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的订单可以修改");
        }
        
        // 获取供应商信息
        BaseSupplier supplier = supplierMapper.selectById(dto.getSupplierId());
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }
        
        order.setSupplierId(dto.getSupplierId());
        order.setSupplierName(supplier.getSupplierName());
        order.setOrderDate(dto.getOrderDate());
        order.setExpectDate(dto.getExpectDate());
        order.setWarehouseId(dto.getWarehouseId());
        order.setDiscountAmount(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO);
        order.setRemark(dto.getRemark());
        
        // 计算总数量和总金额
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (PurOrderDTO.ItemDTO item : dto.getItems()) {
            totalQty = totalQty.add(item.getOrderQty());
            BigDecimal amount = item.getOrderQty().multiply(item.getPrice());
            totalAmount = totalAmount.add(amount);
        }
        order.setTotalQty(totalQty);
        order.setTotalAmount(totalAmount);
        order.setPayableAmount(totalAmount.subtract(order.getDiscountAmount()));
        
        orderMapper.updateById(order);
        
        // 删除旧明细，保存新明细
        LambdaQueryWrapper<PurOrderItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(PurOrderItem::getOrderId, id);
        orderItemMapper.delete(deleteWrapper);
        
        saveOrderItems(id, dto.getItems());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Long id) {
        PurOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("采购订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的订单可以删除");
        }
        
        // 删除明细
        LambdaQueryWrapper<PurOrderItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(PurOrderItem::getOrderId, id);
        orderItemMapper.delete(deleteWrapper);
        
        // 删除主表
        orderMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitOrder(Long id) {
        PurOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("采购订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的订单可以提交");
        }
        
        order.setStatus(1); // 待审核
        orderMapper.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditOrder(Long id, Boolean approved, String auditRemark) {
        PurOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("采购订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException("只有待审核状态的订单可以审核");
        }
        
        order.setStatus(approved ? 2 : 0); // 已审核/退回草稿
        order.setAuditUserId(SecurityUtils.getUserId());
        order.setAuditTime(LocalDateTime.now());
        order.setAuditRemark(auditRemark);
        orderMapper.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeOrder(Long id) {
        PurOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("采购订单不存在");
        }
        if (order.getStatus() != 2 && order.getStatus() != 3) {
            throw new BusinessException("只有已审核或部分入库状态的订单可以关闭");
        }
        
        order.setStatus(5); // 已关闭
        orderMapper.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateReceivedQty(Long orderId) {
        PurOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            return;
        }
        
        // 获取订单明细
        LambdaQueryWrapper<PurOrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurOrderItem::getOrderId, orderId);
        List<PurOrderItem> items = orderItemMapper.selectList(wrapper);
        
        // 检查是否全部入库
        boolean allReceived = true;
        boolean anyReceived = false;
        for (PurOrderItem item : items) {
            if (item.getReceivedQty().compareTo(item.getOrderQty()) < 0) {
                allReceived = false;
            }
            if (item.getReceivedQty().compareTo(BigDecimal.ZERO) > 0) {
                anyReceived = true;
            }
        }
        
        // 更新订单状态
        if (allReceived) {
            order.setStatus(4); // 已完成
        } else if (anyReceived) {
            order.setStatus(3); // 部分入库
        }
        orderMapper.updateById(order);
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        String prefix = "CGDD" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        LambdaQueryWrapper<PurOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(PurOrder::getOrderNo, prefix)
               .orderByDesc(PurOrder::getOrderNo)
               .last("LIMIT 1");
        PurOrder last = orderMapper.selectOne(wrapper);
        
        int seq = 1;
        if (last != null) {
            String lastNo = last.getOrderNo();
            seq = Integer.parseInt(lastNo.substring(prefix.length())) + 1;
        }
        
        return prefix + String.format("%04d", seq);
    }

    /**
     * 保存订单明细
     */
    private void saveOrderItems(Long orderId, List<PurOrderDTO.ItemDTO> items) {
        for (PurOrderDTO.ItemDTO itemDTO : items) {
            BaseGoods goods = goodsMapper.selectById(itemDTO.getGoodsId());
            if (goods == null) {
                throw new BusinessException("商品不存在：" + itemDTO.getGoodsId());
            }
            
            PurOrderItem item = new PurOrderItem();
            item.setOrderId(orderId);
            item.setGoodsId(goods.getId());
            item.setGoodsCode(goods.getGoodsCode());
            item.setGoodsName(goods.getGoodsName());
            item.setSpec(goods.getSpec());
            item.setUnitId(goods.getUnitId());
            
            // 获取单位名称
            if (goods.getUnitId() != null) {
                BaseUnit unit = unitMapper.selectById(goods.getUnitId());
                if (unit != null) {
                    item.setUnitName(unit.getUnitName());
                }
            }
            
            item.setOrderQty(itemDTO.getOrderQty());
            item.setReceivedQty(BigDecimal.ZERO);
            item.setPrice(itemDTO.getPrice());
            item.setAmount(item.getOrderQty().multiply(item.getPrice()));
            item.setTaxRate(itemDTO.getTaxRate() != null ? itemDTO.getTaxRate() : BigDecimal.ZERO);
            item.setTaxAmount(item.getAmount().multiply(item.getTaxRate()).divide(BigDecimal.valueOf(100)));
            item.setRemark(itemDTO.getRemark());
            
            orderItemMapper.insert(item);
        }
    }

    private PurOrderVO convertToVO(PurOrder order) {
        PurOrderVO vo = new PurOrderVO();
        BeanUtils.copyProperties(order, vo);
        vo.setStatusName(getStatusName(order.getStatus()));
        
        // 获取仓库名称
        if (order.getWarehouseId() != null) {
            BaseWarehouse warehouse = warehouseMapper.selectById(order.getWarehouseId());
            if (warehouse != null) {
                vo.setWarehouseName(warehouse.getWarehouseName());
            }
        }
        
        return vo;
    }

    private PurOrderDetailVO convertToDetailVO(PurOrder order) {
        PurOrderDetailVO vo = new PurOrderDetailVO();
        BeanUtils.copyProperties(order, vo);
        vo.setStatusName(getStatusName(order.getStatus()));
        
        // 获取仓库名称
        if (order.getWarehouseId() != null) {
            BaseWarehouse warehouse = warehouseMapper.selectById(order.getWarehouseId());
            if (warehouse != null) {
                vo.setWarehouseName(warehouse.getWarehouseName());
            }
        }
        
        // 获取明细
        LambdaQueryWrapper<PurOrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurOrderItem::getOrderId, order.getId());
        List<PurOrderItem> items = orderItemMapper.selectList(wrapper);
        
        vo.setItems(items.stream().map(item -> {
            PurOrderDetailVO.ItemVO itemVO = new PurOrderDetailVO.ItemVO();
            BeanUtils.copyProperties(item, itemVO);
            // 计算剩余可入库数量
            itemVO.setRemainQty(item.getOrderQty().subtract(item.getReceivedQty()));
            return itemVO;
        }).collect(Collectors.toList()));
        
        return vo;
    }

    private String getStatusName(Integer status) {
        if (status == null) return "";
        return switch (status) {
            case 0 -> "草稿";
            case 1 -> "待审核";
            case 2 -> "已审核";
            case 3 -> "部分入库";
            case 4 -> "已完成";
            case 5 -> "已关闭";
            default -> "";
        };
    }
}
