package com.erp.sale.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.base.domain.entity.BaseCustomer;
import com.erp.base.domain.entity.BaseGoods;
import com.erp.base.domain.entity.BaseUnit;
import com.erp.base.domain.entity.BaseWarehouse;
import com.erp.base.mapper.BaseCustomerMapper;
import com.erp.base.mapper.BaseGoodsMapper;
import com.erp.base.mapper.BaseUnitMapper;
import com.erp.base.mapper.BaseWarehouseMapper;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.framework.security.SecurityUtils;
import com.erp.sale.domain.dto.SaleDeliveryDTO;
import com.erp.sale.domain.dto.SaleDeliveryQueryDTO;
import com.erp.sale.domain.entity.SaleDelivery;
import com.erp.sale.domain.entity.SaleDeliveryItem;
import com.erp.sale.domain.entity.SaleOrder;
import com.erp.sale.domain.entity.SaleOrderItem;
import com.erp.sale.domain.vo.SaleDeliveryDetailVO;
import com.erp.sale.domain.vo.SaleDeliveryVO;
import com.erp.sale.mapper.SaleDeliveryItemMapper;
import com.erp.sale.mapper.SaleDeliveryMapper;
import com.erp.sale.mapper.SaleOrderItemMapper;
import com.erp.sale.mapper.SaleOrderMapper;
import com.erp.sale.service.IReceivableService;
import com.erp.sale.service.ISaleDeliveryService;
import com.erp.sale.service.ISaleOrderService;
import com.erp.sale.service.ISaleStockService;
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
 * 销售发货服务实现
 */
@Service
public class SaleDeliveryServiceImpl implements ISaleDeliveryService {

    private final SaleDeliveryMapper deliveryMapper;
    private final SaleDeliveryItemMapper deliveryItemMapper;
    private final SaleOrderMapper orderMapper;
    private final SaleOrderItemMapper orderItemMapper;
    private final BaseCustomerMapper customerMapper;
    private final BaseWarehouseMapper warehouseMapper;
    private final BaseGoodsMapper goodsMapper;
    private final BaseUnitMapper unitMapper;
    private final ISaleStockService stockService;
    private final IReceivableService receivableService;
    private final ISaleOrderService orderService;

    public SaleDeliveryServiceImpl(SaleDeliveryMapper deliveryMapper,
                                   SaleDeliveryItemMapper deliveryItemMapper,
                                   SaleOrderMapper orderMapper,
                                   SaleOrderItemMapper orderItemMapper,
                                   BaseCustomerMapper customerMapper,
                                   BaseWarehouseMapper warehouseMapper,
                                   BaseGoodsMapper goodsMapper,
                                   BaseUnitMapper unitMapper,
                                   ISaleStockService stockService,
                                   IReceivableService receivableService,
                                   ISaleOrderService orderService) {
        this.deliveryMapper = deliveryMapper;
        this.deliveryItemMapper = deliveryItemMapper;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.customerMapper = customerMapper;
        this.warehouseMapper = warehouseMapper;
        this.goodsMapper = goodsMapper;
        this.unitMapper = unitMapper;
        this.stockService = stockService;
        this.receivableService = receivableService;
        this.orderService = orderService;
    }

    @Override
    public PageResult<SaleDeliveryVO> queryPage(SaleDeliveryQueryDTO query) {
        Page<SaleDelivery> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<SaleDelivery> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getDeliveryNo()), SaleDelivery::getDeliveryNo, query.getDeliveryNo())
               .like(StringUtils.hasText(query.getOrderNo()), SaleDelivery::getOrderNo, query.getOrderNo())
               .eq(query.getCustomerId() != null, SaleDelivery::getCustomerId, query.getCustomerId())
               .eq(query.getWarehouseId() != null, SaleDelivery::getWarehouseId, query.getWarehouseId())
               .eq(query.getStatus() != null, SaleDelivery::getStatus, query.getStatus())
               .ge(query.getStartDate() != null, SaleDelivery::getDeliveryDate, query.getStartDate())
               .le(query.getEndDate() != null, SaleDelivery::getDeliveryDate, query.getEndDate())
               .orderByDesc(SaleDelivery::getCreateTime);

        Page<SaleDelivery> result = deliveryMapper.selectPage(page, wrapper);
        
        List<SaleDeliveryVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public SaleDeliveryDetailVO getDetailById(Long id) {
        SaleDelivery delivery = deliveryMapper.selectById(id);
        if (delivery == null) {
            throw new BusinessException("发货单不存在");
        }
        return convertToDetailVO(delivery);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addDelivery(SaleDeliveryDTO dto) {
        // 获取销售订单
        SaleOrder order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("销售订单不存在");
        }
        if (order.getStatus() != 2 && order.getStatus() != 3) {
            throw new BusinessException("只有已审核或部分发货状态的订单可以发货");
        }
        
        // 获取仓库信息
        BaseWarehouse warehouse = warehouseMapper.selectById(dto.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }
        
        // 检查库存
        for (SaleDeliveryDTO.ItemDTO item : dto.getItems()) {
            if (!stockService.checkStock(dto.getWarehouseId(), item.getGoodsId(), item.getDeliveryQty())) {
                BaseGoods goods = goodsMapper.selectById(item.getGoodsId());
                String goodsName = goods != null ? goods.getGoodsName() : String.valueOf(item.getGoodsId());
                throw new BusinessException("商品【" + goodsName + "】库存不足");
            }
        }
        
        SaleDelivery delivery = new SaleDelivery();
        delivery.setDeliveryNo(generateDeliveryNo());
        delivery.setOrderId(order.getId());
        delivery.setOrderNo(order.getOrderNo());
        delivery.setCustomerId(order.getCustomerId());
        delivery.setCustomerName(order.getCustomerName());
        delivery.setWarehouseId(dto.getWarehouseId());
        delivery.setWarehouseName(warehouse.getWarehouseName());
        delivery.setDeliveryDate(dto.getDeliveryDate());
        delivery.setDeliveryAddress(dto.getDeliveryAddress() != null ? dto.getDeliveryAddress() : order.getDeliveryAddress());
        delivery.setContact(dto.getContact() != null ? dto.getContact() : order.getContact());
        delivery.setContactPhone(dto.getContactPhone() != null ? dto.getContactPhone() : order.getContactPhone());
        delivery.setLogisticsCompany(dto.getLogisticsCompany());
        delivery.setLogisticsNo(dto.getLogisticsNo());
        delivery.setStatus(0); // 草稿
        delivery.setOperatorId(SecurityUtils.getUserId());
        delivery.setRemark(dto.getRemark());
        
        // 计算总数量和总金额
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SaleDeliveryDTO.ItemDTO item : dto.getItems()) {
            totalQty = totalQty.add(item.getDeliveryQty());
            BigDecimal price = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;
            totalAmount = totalAmount.add(item.getDeliveryQty().multiply(price));
        }
        delivery.setTotalQty(totalQty);
        delivery.setTotalAmount(totalAmount);
        
        deliveryMapper.insert(delivery);
        
        // 保存明细
        saveDeliveryItems(delivery.getId(), dto);
        
        return delivery.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmDelivery(Long id) {
        SaleDelivery delivery = deliveryMapper.selectById(id);
        if (delivery == null) {
            throw new BusinessException("发货单不存在");
        }
        if (delivery.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的发货单可以确认");
        }
        
        // 获取发货明细
        LambdaQueryWrapper<SaleDeliveryItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleDeliveryItem::getDeliveryId, id);
        List<SaleDeliveryItem> items = deliveryItemMapper.selectList(wrapper);
        
        Long operatorId = SecurityUtils.getUserId();
        
        // 减少库存
        for (SaleDeliveryItem item : items) {
            stockService.decreaseStock(
                    delivery.getWarehouseId(),
                    item.getGoodsId(),
                    item.getGoodsCode(),
                    item.getGoodsName(),
                    item.getDeliveryQty(),
                    item.getPrice(),
                    "DELIVERY",
                    delivery.getId(),
                    delivery.getDeliveryNo(),
                    operatorId
            );
            
            // 更新订单明细已发货数量
            if (item.getOrderItemId() != null) {
                SaleOrderItem orderItem = orderItemMapper.selectById(item.getOrderItemId());
                if (orderItem != null) {
                    orderItem.setDeliveredQty(orderItem.getDeliveredQty().add(item.getDeliveryQty()));
                    orderItemMapper.updateById(orderItem);
                }
            }
        }
        
        // 更新订单状态
        orderService.updateDeliveredQty(delivery.getOrderId());
        
        // 获取客户信息
        BaseCustomer customer = customerMapper.selectById(delivery.getCustomerId());
        Integer paymentDays = customer != null ? customer.getPaymentDays() : null;
        
        // 生成应收账款
        receivableService.createReceivable(
                delivery.getCustomerId(),
                delivery.getCustomerName(),
                "DELIVERY",
                delivery.getId(),
                delivery.getDeliveryNo(),
                delivery.getDeliveryDate(),
                delivery.getTotalAmount(),
                paymentDays
        );
        
        // 更新发货单状态
        delivery.setStatus(1); // 已确认
        deliveryMapper.updateById(delivery);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDelivery(Long id) {
        SaleDelivery delivery = deliveryMapper.selectById(id);
        if (delivery == null) {
            throw new BusinessException("发货单不存在");
        }
        if (delivery.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的发货单可以删除");
        }
        
        // 删除明细
        LambdaQueryWrapper<SaleDeliveryItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(SaleDeliveryItem::getDeliveryId, id);
        deliveryItemMapper.delete(deleteWrapper);
        
        deliveryMapper.deleteById(id);
    }

    private String generateDeliveryNo() {
        String prefix = "XSFH" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        LambdaQueryWrapper<SaleDelivery> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(SaleDelivery::getDeliveryNo, prefix)
               .orderByDesc(SaleDelivery::getDeliveryNo)
               .last("LIMIT 1");
        SaleDelivery last = deliveryMapper.selectOne(wrapper);
        
        int seq = 1;
        if (last != null) {
            String lastNo = last.getDeliveryNo();
            seq = Integer.parseInt(lastNo.substring(prefix.length())) + 1;
        }
        
        return prefix + String.format("%04d", seq);
    }

    private void saveDeliveryItems(Long deliveryId, SaleDeliveryDTO dto) {
        for (SaleDeliveryDTO.ItemDTO itemDTO : dto.getItems()) {
            BaseGoods goods = goodsMapper.selectById(itemDTO.getGoodsId());
            if (goods == null) {
                throw new BusinessException("商品不存在：" + itemDTO.getGoodsId());
            }
            
            // 检查发货数量是否超过剩余数量
            if (itemDTO.getOrderItemId() != null) {
                SaleOrderItem orderItem = orderItemMapper.selectById(itemDTO.getOrderItemId());
                if (orderItem != null) {
                    BigDecimal remainQty = orderItem.getOrderQty().subtract(orderItem.getDeliveredQty());
                    if (itemDTO.getDeliveryQty().compareTo(remainQty) > 0) {
                        throw new BusinessException("商品【" + goods.getGoodsName() + "】发货数量超过剩余可发货数量");
                    }
                }
            }
            
            SaleDeliveryItem item = new SaleDeliveryItem();
            item.setDeliveryId(deliveryId);
            item.setOrderItemId(itemDTO.getOrderItemId());
            item.setGoodsId(goods.getId());
            item.setGoodsCode(goods.getGoodsCode());
            item.setGoodsName(goods.getGoodsName());
            item.setSpec(goods.getSpec());
            
            if (goods.getUnitId() != null) {
                BaseUnit unit = unitMapper.selectById(goods.getUnitId());
                if (unit != null) {
                    item.setUnitName(unit.getUnitName());
                }
            }
            
            // 获取订单明细的订购数量
            if (itemDTO.getOrderItemId() != null) {
                SaleOrderItem orderItem = orderItemMapper.selectById(itemDTO.getOrderItemId());
                if (orderItem != null) {
                    item.setOrderQty(orderItem.getOrderQty());
                    item.setPrice(orderItem.getPrice());
                }
            }
            
            item.setDeliveryQty(itemDTO.getDeliveryQty());
            if (item.getPrice() == null) {
                item.setPrice(itemDTO.getPrice() != null ? itemDTO.getPrice() : BigDecimal.ZERO);
            }
            item.setAmount(item.getDeliveryQty().multiply(item.getPrice()));
            item.setRemark(itemDTO.getRemark());
            
            deliveryItemMapper.insert(item);
        }
    }

    private SaleDeliveryVO convertToVO(SaleDelivery delivery) {
        SaleDeliveryVO vo = new SaleDeliveryVO();
        BeanUtils.copyProperties(delivery, vo);
        vo.setStatusName(getStatusName(delivery.getStatus()));
        return vo;
    }

    private SaleDeliveryDetailVO convertToDetailVO(SaleDelivery delivery) {
        SaleDeliveryDetailVO vo = new SaleDeliveryDetailVO();
        BeanUtils.copyProperties(delivery, vo);
        vo.setStatusName(getStatusName(delivery.getStatus()));
        
        // 获取明细
        LambdaQueryWrapper<SaleDeliveryItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleDeliveryItem::getDeliveryId, delivery.getId());
        List<SaleDeliveryItem> items = deliveryItemMapper.selectList(wrapper);
        
        vo.setItems(items.stream().map(item -> {
            SaleDeliveryDetailVO.ItemVO itemVO = new SaleDeliveryDetailVO.ItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList()));
        
        return vo;
    }

    private String getStatusName(Integer status) {
        if (status == null) return "";
        return switch (status) {
            case 0 -> "草稿";
            case 1 -> "已确认";
            default -> "";
        };
    }
}
