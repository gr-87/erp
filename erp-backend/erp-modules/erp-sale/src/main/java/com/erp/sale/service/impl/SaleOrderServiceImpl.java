package com.erp.sale.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.base.domain.entity.BaseCustomer;
import com.erp.base.domain.entity.BaseGoods;
import com.erp.base.domain.entity.BaseUnit;
import com.erp.base.mapper.BaseCustomerMapper;
import com.erp.base.mapper.BaseGoodsMapper;
import com.erp.base.mapper.BaseUnitMapper;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.framework.security.SecurityUtils;
import com.erp.sale.domain.dto.SaleOrderDTO;
import com.erp.sale.domain.dto.SaleOrderQueryDTO;
import com.erp.sale.domain.entity.SaleOrder;
import com.erp.sale.domain.entity.SaleOrderItem;
import com.erp.sale.domain.vo.SaleOrderDetailVO;
import com.erp.sale.domain.vo.SaleOrderVO;
import com.erp.sale.mapper.SaleOrderItemMapper;
import com.erp.sale.mapper.SaleOrderMapper;
import com.erp.sale.service.IReceivableService;
import com.erp.sale.service.ISaleOrderService;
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
 * 销售订单服务实现
 */
@Service
public class SaleOrderServiceImpl implements ISaleOrderService {

    private final SaleOrderMapper orderMapper;
    private final SaleOrderItemMapper orderItemMapper;
    private final BaseCustomerMapper customerMapper;
    private final BaseGoodsMapper goodsMapper;
    private final BaseUnitMapper unitMapper;
    private final IReceivableService receivableService;

    public SaleOrderServiceImpl(SaleOrderMapper orderMapper,
                                SaleOrderItemMapper orderItemMapper,
                                BaseCustomerMapper customerMapper,
                                BaseGoodsMapper goodsMapper,
                                BaseUnitMapper unitMapper,
                                IReceivableService receivableService) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.customerMapper = customerMapper;
        this.goodsMapper = goodsMapper;
        this.unitMapper = unitMapper;
        this.receivableService = receivableService;
    }

    @Override
    public PageResult<SaleOrderVO> queryPage(SaleOrderQueryDTO query) {
        Page<SaleOrder> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<SaleOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getOrderNo()), SaleOrder::getOrderNo, query.getOrderNo())
               .eq(query.getCustomerId() != null, SaleOrder::getCustomerId, query.getCustomerId())
               .eq(query.getSalesmanId() != null, SaleOrder::getSalesmanId, query.getSalesmanId())
               .eq(query.getStatus() != null, SaleOrder::getStatus, query.getStatus())
               .ge(query.getStartDate() != null, SaleOrder::getOrderDate, query.getStartDate())
               .le(query.getEndDate() != null, SaleOrder::getOrderDate, query.getEndDate())
               .orderByDesc(SaleOrder::getCreateTime);

        Page<SaleOrder> result = orderMapper.selectPage(page, wrapper);
        
        List<SaleOrderVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public SaleOrderDetailVO getDetailById(Long id) {
        SaleOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("销售订单不存在");
        }
        return convertToDetailVO(order);
    }

    @Override
    public List<SaleOrderVO> getPendingDeliveryOrders() {
        // 获取已审核和部分发货的订单
        LambdaQueryWrapper<SaleOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(SaleOrder::getStatus, Arrays.asList(2, 3)) // 已审核、部分发货
               .orderByDesc(SaleOrder::getCreateTime);
        
        List<SaleOrder> orders = orderMapper.selectList(wrapper);
        return orders.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addOrder(SaleOrderDTO dto) {
        BaseCustomer customer = customerMapper.selectById(dto.getCustomerId());
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }
        
        // 检查客户信用额度
        checkCustomerCredit(customer, dto);
        
        SaleOrder order = new SaleOrder();
        order.setOrderNo(generateOrderNo());
        order.setCustomerId(dto.getCustomerId());
        order.setCustomerName(customer.getCustomerName());
        order.setOrderDate(dto.getOrderDate());
        order.setExpectDate(dto.getExpectDate());
        order.setDeliveryAddress(dto.getDeliveryAddress() != null ? dto.getDeliveryAddress() : customer.getAddress());
        order.setContact(dto.getContact() != null ? dto.getContact() : customer.getContact());
        order.setContactPhone(dto.getContactPhone() != null ? dto.getContactPhone() : customer.getPhone());
        order.setDiscountRate(dto.getDiscountRate() != null ? dto.getDiscountRate() : BigDecimal.ZERO);
        order.setSettlementType(dto.getSettlementType() != null ? dto.getSettlementType() : 1);
        order.setSalesmanId(dto.getSalesmanId() != null ? dto.getSalesmanId() : SecurityUtils.getUserId());
        order.setOperatorId(SecurityUtils.getUserId());
        order.setStatus(0); // 草稿
        order.setPaymentStatus(0);
        order.setReceivedAmount(BigDecimal.ZERO);
        order.setRemark(dto.getRemark());
        
        // 计算总数量和总金额
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SaleOrderDTO.ItemDTO item : dto.getItems()) {
            totalQty = totalQty.add(item.getOrderQty());
            BigDecimal itemDiscount = item.getDiscountRate() != null ? item.getDiscountRate() : BigDecimal.ZERO;
            BigDecimal amount = item.getOrderQty().multiply(item.getPrice())
                    .multiply(BigDecimal.valueOf(100).subtract(itemDiscount))
                    .divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
            totalAmount = totalAmount.add(amount);
        }
        order.setTotalQty(totalQty);
        order.setTotalAmount(totalAmount);
        
        // 计算优惠金额和应收金额
        BigDecimal discountAmount = totalAmount.multiply(order.getDiscountRate())
                .divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
        order.setDiscountAmount(discountAmount);
        order.setReceivableAmount(totalAmount.subtract(discountAmount));
        
        orderMapper.insert(order);
        
        // 保存明细
        saveOrderItems(order.getId(), dto.getItems());
        
        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrder(Long id, SaleOrderDTO dto) {
        SaleOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("销售订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的订单可以修改");
        }
        
        BaseCustomer customer = customerMapper.selectById(dto.getCustomerId());
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }
        
        order.setCustomerId(dto.getCustomerId());
        order.setCustomerName(customer.getCustomerName());
        order.setOrderDate(dto.getOrderDate());
        order.setExpectDate(dto.getExpectDate());
        order.setDeliveryAddress(dto.getDeliveryAddress());
        order.setContact(dto.getContact());
        order.setContactPhone(dto.getContactPhone());
        order.setDiscountRate(dto.getDiscountRate() != null ? dto.getDiscountRate() : BigDecimal.ZERO);
        order.setSettlementType(dto.getSettlementType());
        order.setSalesmanId(dto.getSalesmanId());
        order.setRemark(dto.getRemark());
        
        // 计算总数量和总金额
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SaleOrderDTO.ItemDTO item : dto.getItems()) {
            totalQty = totalQty.add(item.getOrderQty());
            BigDecimal itemDiscount = item.getDiscountRate() != null ? item.getDiscountRate() : BigDecimal.ZERO;
            BigDecimal amount = item.getOrderQty().multiply(item.getPrice())
                    .multiply(BigDecimal.valueOf(100).subtract(itemDiscount))
                    .divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
            totalAmount = totalAmount.add(amount);
        }
        order.setTotalQty(totalQty);
        order.setTotalAmount(totalAmount);
        
        BigDecimal discountAmount = totalAmount.multiply(order.getDiscountRate())
                .divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
        order.setDiscountAmount(discountAmount);
        order.setReceivableAmount(totalAmount.subtract(discountAmount));
        
        orderMapper.updateById(order);
        
        // 删除旧明细，保存新明细
        LambdaQueryWrapper<SaleOrderItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(SaleOrderItem::getOrderId, id);
        orderItemMapper.delete(deleteWrapper);
        
        saveOrderItems(id, dto.getItems());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Long id) {
        SaleOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("销售订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的订单可以删除");
        }
        
        // 删除明细
        LambdaQueryWrapper<SaleOrderItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(SaleOrderItem::getOrderId, id);
        orderItemMapper.delete(deleteWrapper);
        
        orderMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitOrder(Long id) {
        SaleOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("销售订单不存在");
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
        SaleOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("销售订单不存在");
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
        SaleOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("销售订单不存在");
        }
        if (order.getStatus() != 2 && order.getStatus() != 3) {
            throw new BusinessException("只有已审核或部分发货状态的订单可以关闭");
        }
        
        order.setStatus(6); // 已关闭
        orderMapper.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDeliveredQty(Long orderId) {
        SaleOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            return;
        }
        
        // 获取订单明细
        LambdaQueryWrapper<SaleOrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleOrderItem::getOrderId, orderId);
        List<SaleOrderItem> items = orderItemMapper.selectList(wrapper);
        
        // 检查是否全部发货
        boolean allDelivered = true;
        boolean anyDelivered = false;
        for (SaleOrderItem item : items) {
            if (item.getDeliveredQty().compareTo(item.getOrderQty()) < 0) {
                allDelivered = false;
            }
            if (item.getDeliveredQty().compareTo(BigDecimal.ZERO) > 0) {
                anyDelivered = true;
            }
        }
        
        // 更新订单状态
        if (allDelivered) {
            order.setStatus(4); // 已发货
        } else if (anyDelivered) {
            order.setStatus(3); // 部分发货
        }
        orderMapper.updateById(order);
    }

    /**
     * 检查客户信用额度
     */
    private void checkCustomerCredit(BaseCustomer customer, SaleOrderDTO dto) {
        if (customer.getCreditLimit() == null || customer.getCreditLimit().compareTo(BigDecimal.ZERO) <= 0) {
            return; // 没有设置信用额度，不检查
        }
        
        // 计算订单金额
        BigDecimal orderAmount = BigDecimal.ZERO;
        for (SaleOrderDTO.ItemDTO item : dto.getItems()) {
            orderAmount = orderAmount.add(item.getOrderQty().multiply(item.getPrice()));
        }
        
        // 获取客户当前欠款
        BigDecimal unreceiveAmount = receivableService.getCustomerUnreceiveAmount(customer.getId());
        
        // 检查是否超过信用额度
        if (unreceiveAmount.add(orderAmount).compareTo(customer.getCreditLimit()) > 0) {
            throw new BusinessException("客户信用额度不足，当前欠款：" + unreceiveAmount + 
                    "，信用额度：" + customer.getCreditLimit());
        }
    }

    private String generateOrderNo() {
        String prefix = "XSDD" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        LambdaQueryWrapper<SaleOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(SaleOrder::getOrderNo, prefix)
               .orderByDesc(SaleOrder::getOrderNo)
               .last("LIMIT 1");
        SaleOrder last = orderMapper.selectOne(wrapper);
        
        int seq = 1;
        if (last != null) {
            String lastNo = last.getOrderNo();
            seq = Integer.parseInt(lastNo.substring(prefix.length())) + 1;
        }
        
        return prefix + String.format("%04d", seq);
    }

    private void saveOrderItems(Long orderId, List<SaleOrderDTO.ItemDTO> items) {
        for (SaleOrderDTO.ItemDTO itemDTO : items) {
            BaseGoods goods = goodsMapper.selectById(itemDTO.getGoodsId());
            if (goods == null) {
                throw new BusinessException("商品不存在：" + itemDTO.getGoodsId());
            }
            
            // 检查销售价格是否低于最低售价
            if (goods.getMinPrice() != null && itemDTO.getPrice().compareTo(goods.getMinPrice()) < 0) {
                throw new BusinessException("商品【" + goods.getGoodsName() + "】销售价格不能低于最低售价：" + goods.getMinPrice());
            }
            
            SaleOrderItem item = new SaleOrderItem();
            item.setOrderId(orderId);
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
            
            item.setOrderQty(itemDTO.getOrderQty());
            item.setDeliveredQty(BigDecimal.ZERO);
            item.setPrice(itemDTO.getPrice());
            item.setDiscountRate(itemDTO.getDiscountRate() != null ? itemDTO.getDiscountRate() : BigDecimal.ZERO);
            
            BigDecimal amount = item.getOrderQty().multiply(item.getPrice())
                    .multiply(BigDecimal.valueOf(100).subtract(item.getDiscountRate()))
                    .divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
            item.setAmount(amount);
            
            item.setCostPrice(goods.getCostPrice() != null ? goods.getCostPrice() : BigDecimal.ZERO);
            item.setTaxRate(itemDTO.getTaxRate() != null ? itemDTO.getTaxRate() : BigDecimal.ZERO);
            item.setRemark(itemDTO.getRemark());
            
            orderItemMapper.insert(item);
        }
    }

    private SaleOrderVO convertToVO(SaleOrder order) {
        SaleOrderVO vo = new SaleOrderVO();
        BeanUtils.copyProperties(order, vo);
        vo.setStatusName(getStatusName(order.getStatus()));
        vo.setPaymentStatusName(getPaymentStatusName(order.getPaymentStatus()));
        return vo;
    }

    private SaleOrderDetailVO convertToDetailVO(SaleOrder order) {
        SaleOrderDetailVO vo = new SaleOrderDetailVO();
        BeanUtils.copyProperties(order, vo);
        vo.setStatusName(getStatusName(order.getStatus()));
        
        // 获取明细
        LambdaQueryWrapper<SaleOrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleOrderItem::getOrderId, order.getId());
        List<SaleOrderItem> items = orderItemMapper.selectList(wrapper);
        
        vo.setItems(items.stream().map(item -> {
            SaleOrderDetailVO.ItemVO itemVO = new SaleOrderDetailVO.ItemVO();
            BeanUtils.copyProperties(item, itemVO);
            itemVO.setRemainQty(item.getOrderQty().subtract(item.getDeliveredQty()));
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
            case 3 -> "部分发货";
            case 4 -> "已发货";
            case 5 -> "已完成";
            case 6 -> "已关闭";
            default -> "";
        };
    }

    private String getPaymentStatusName(Integer status) {
        if (status == null) return "";
        return switch (status) {
            case 0 -> "未付";
            case 1 -> "部分付";
            case 2 -> "已付清";
            default -> "";
        };
    }
}
