package com.erp.pos.service.impl;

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
import com.erp.pos.domain.dto.PosSaleDTO;
import com.erp.pos.domain.dto.PosSaleQueryDTO;
import com.erp.pos.domain.entity.PosSale;
import com.erp.pos.domain.entity.PosSaleItem;
import com.erp.pos.domain.entity.PosSalePayment;
import com.erp.pos.domain.vo.PosSaleDetailVO;
import com.erp.pos.domain.vo.PosSaleVO;
import com.erp.pos.mapper.PosSaleItemMapper;
import com.erp.pos.mapper.PosSaleMapper;
import com.erp.pos.mapper.PosSalePaymentMapper;
import com.erp.pos.service.IPosSaleService;
import com.erp.purchase.domain.entity.WmsStock;
import com.erp.wms.service.IWmsStockService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 零售服务实现
 */
@Service
public class PosSaleServiceImpl implements IPosSaleService {

    private final PosSaleMapper saleMapper;
    private final PosSaleItemMapper saleItemMapper;
    private final PosSalePaymentMapper paymentMapper;
    private final BaseWarehouseMapper warehouseMapper;
    private final BaseGoodsMapper goodsMapper;
    private final BaseUnitMapper unitMapper;
    private final IWmsStockService stockService;

    public PosSaleServiceImpl(PosSaleMapper saleMapper,
                              PosSaleItemMapper saleItemMapper,
                              PosSalePaymentMapper paymentMapper,
                              BaseWarehouseMapper warehouseMapper,
                              BaseGoodsMapper goodsMapper,
                              BaseUnitMapper unitMapper,
                              IWmsStockService stockService) {
        this.saleMapper = saleMapper;
        this.saleItemMapper = saleItemMapper;
        this.paymentMapper = paymentMapper;
        this.warehouseMapper = warehouseMapper;
        this.goodsMapper = goodsMapper;
        this.unitMapper = unitMapper;
        this.stockService = stockService;
    }

    @Override
    public PageResult<PosSaleVO> queryPage(PosSaleQueryDTO query) {
        Page<PosSale> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<PosSale> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getSaleNo()), PosSale::getSaleNo, query.getSaleNo())
               .eq(query.getWarehouseId() != null, PosSale::getWarehouseId, query.getWarehouseId())
               .eq(query.getCashierId() != null, PosSale::getCashierId, query.getCashierId())
               .eq(query.getStatus() != null, PosSale::getStatus, query.getStatus())
               .ge(query.getStartDate() != null, PosSale::getSaleDate, query.getStartDate())
               .le(query.getEndDate() != null, PosSale::getSaleDate, query.getEndDate())
               .ne(PosSale::getStatus, 0) // 排除挂单
               .orderByDesc(PosSale::getCreateTime);

        Page<PosSale> result = saleMapper.selectPage(page, wrapper);
        
        List<PosSaleVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public PosSaleDetailVO getDetailById(Long id) {
        PosSale sale = saleMapper.selectById(id);
        if (sale == null) {
            throw new BusinessException("零售单不存在");
        }
        return convertToDetailVO(sale);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSale(PosSaleDTO dto) {
        BaseWarehouse warehouse = warehouseMapper.selectById(dto.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException("门店不存在");
        }
        
        // 验证库存
        validateStock(dto.getWarehouseId(), dto.getItems());
        
        PosSale sale = new PosSale();
        sale.setSaleNo(generateSaleNo());
        sale.setWarehouseId(dto.getWarehouseId());
        sale.setWarehouseName(warehouse.getWarehouseName());
        sale.setSaleDate(LocalDate.now());
        sale.setSaleTime(LocalDateTime.now());
        sale.setMemberId(dto.getMemberId());
        sale.setCashierId(SecurityUtils.getUserId());
        sale.setCashierName(SecurityUtils.getUsername());
        sale.setStatus(1); // 已完成
        sale.setRemark(dto.getRemark());
        sale.setDiscountAmount(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO);
        
        saleMapper.insert(sale);
        
        // 保存明细并计算金额
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (PosSaleDTO.ItemDTO itemDTO : dto.getItems()) {
            PosSaleItem item = createSaleItem(sale.getId(), dto.getWarehouseId(), itemDTO);
            saleItemMapper.insert(item);
            
            totalQty = totalQty.add(item.getQty());
            totalAmount = totalAmount.add(item.getAmount());
        }
        
        sale.setTotalQty(totalQty);
        sale.setTotalAmount(totalAmount);
        sale.setReceivableAmount(totalAmount.subtract(sale.getDiscountAmount()));
        sale.setReceivedAmount(dto.getReceivedAmount() != null ? dto.getReceivedAmount() : sale.getReceivableAmount());
        sale.setChangeAmount(sale.getReceivedAmount().subtract(sale.getReceivableAmount()));
        
        saleMapper.updateById(sale);
        
        // 保存支付记录
        if (dto.getPayments() != null && !dto.getPayments().isEmpty()) {
            for (PosSaleDTO.PaymentDTO paymentDTO : dto.getPayments()) {
                PosSalePayment payment = new PosSalePayment();
                payment.setSaleId(sale.getId());
                payment.setPaymentMethod(paymentDTO.getPaymentMethod());
                payment.setAmount(paymentDTO.getAmount());
                payment.setPaymentNo(paymentDTO.getPaymentNo());
                payment.setPaymentTime(LocalDateTime.now());
                paymentMapper.insert(payment);
            }
        }
        
        // 扣减库存
        Long operatorId = SecurityUtils.getUserId();
        for (PosSaleDTO.ItemDTO itemDTO : dto.getItems()) {
            BaseGoods goods = goodsMapper.selectById(itemDTO.getGoodsId());
            stockService.decreaseStock(
                    dto.getWarehouseId(),
                    itemDTO.getGoodsId(),
                    goods != null ? goods.getGoodsCode() : null,
                    goods != null ? goods.getGoodsName() : null,
                    itemDTO.getQty(),
                    3, // 零售出库
                    "POS_SALE",
                    sale.getId(),
                    sale.getSaleNo(),
                    operatorId
            );
        }
        
        return sale.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long holdSale(PosSaleDTO dto) {
        BaseWarehouse warehouse = warehouseMapper.selectById(dto.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException("门店不存在");
        }
        
        PosSale sale = new PosSale();
        sale.setSaleNo(generateSaleNo());
        sale.setWarehouseId(dto.getWarehouseId());
        sale.setWarehouseName(warehouse.getWarehouseName());
        sale.setSaleDate(LocalDate.now());
        sale.setSaleTime(LocalDateTime.now());
        sale.setMemberId(dto.getMemberId());
        sale.setCashierId(SecurityUtils.getUserId());
        sale.setCashierName(SecurityUtils.getUsername());
        sale.setStatus(0); // 挂单
        sale.setRemark(dto.getRemark());
        sale.setDiscountAmount(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO);
        
        saleMapper.insert(sale);
        
        // 保存明细
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (PosSaleDTO.ItemDTO itemDTO : dto.getItems()) {
            PosSaleItem item = createSaleItem(sale.getId(), dto.getWarehouseId(), itemDTO);
            saleItemMapper.insert(item);
            stockService.lockStock(
                    dto.getWarehouseId(),
                    itemDTO.getGoodsId(),
                    itemDTO.getQty(),
                    "POS_HOLD",
                    sale.getId(),
                    sale.getSaleNo(),
                    SecurityUtils.getUserId()
            );
            
            totalQty = totalQty.add(item.getQty());
            totalAmount = totalAmount.add(item.getAmount());
        }
        
        sale.setTotalQty(totalQty);
        sale.setTotalAmount(totalAmount);
        sale.setReceivableAmount(totalAmount.subtract(sale.getDiscountAmount()));
        sale.setReceivedAmount(BigDecimal.ZERO);
        sale.setChangeAmount(BigDecimal.ZERO);
        
        saleMapper.updateById(sale);
        
        return sale.getId();
    }

    @Override
    public List<PosSaleVO> getHeldSales() {
        LambdaQueryWrapper<PosSale> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PosSale::getStatus, 0) // 挂单状态
               .eq(PosSale::getCashierId, SecurityUtils.getUserId())
               .orderByDesc(PosSale::getCreateTime);
        
        List<PosSale> sales = saleMapper.selectList(wrapper);
        return sales.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelHeldSale(Long id) {
        PosSale sale = saleMapper.selectById(id);
        if (sale == null) {
            throw new BusinessException("零售单不存在");
        }
        if (sale.getStatus() != 0) {
            throw new BusinessException("只有挂单状态可以取消");
        }

        LambdaQueryWrapper<PosSaleItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(PosSaleItem::getSaleId, id);
        List<PosSaleItem> heldItems = saleItemMapper.selectList(itemWrapper);

        Map<Long, BigDecimal> oldQtyMap = aggregateSaleItems(heldItems);
        for (Map.Entry<Long, BigDecimal> entry : oldQtyMap.entrySet()) {
            WmsStock stock = stockService.getStock(sale.getWarehouseId(), entry.getKey());
            if (stock == null || stock.getLockQty() == null || stock.getLockQty().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal unlockQty = entry.getValue().min(stock.getLockQty());
            if (unlockQty.compareTo(BigDecimal.ZERO) > 0) {
                stockService.unlockStock(
                        sale.getWarehouseId(),
                        entry.getKey(),
                        unlockQty,
                        "POS_HOLD_CANCEL",
                        sale.getId(),
                        sale.getSaleNo(),
                        SecurityUtils.getUserId()
                );
            }
        }
        
        // 删除明细
        LambdaQueryWrapper<PosSaleItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(PosSaleItem::getSaleId, id);
        saleItemMapper.delete(deleteWrapper);
        
        // 删除主表
        saleMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long resumeSale(Long id, PosSaleDTO dto) {
        PosSale sale = saleMapper.selectById(id);
        if (sale == null) {
            throw new BusinessException("零售单不存在");
        }
        if (sale.getStatus() != 0) {
            throw new BusinessException("只有挂单状态可以取单");
        }

        LambdaQueryWrapper<PosSaleItem> oldItemWrapper = new LambdaQueryWrapper<>();
        oldItemWrapper.eq(PosSaleItem::getSaleId, id);
        List<PosSaleItem> oldItems = saleItemMapper.selectList(oldItemWrapper);
        Map<Long, BigDecimal> oldQtyMap = aggregateSaleItems(oldItems);
        Map<Long, BigDecimal> newQtyMap = aggregateDtoItems(dto.getItems());

        validateStockForHoldResume(sale.getWarehouseId(), oldQtyMap, newQtyMap);

        Set<Long> allGoodsIds = new HashSet<>(oldQtyMap.keySet());
        allGoodsIds.addAll(newQtyMap.keySet());
        Long operatorId = SecurityUtils.getUserId();
        for (Long goodsId : allGoodsIds) {
            BigDecimal oldQty = oldQtyMap.getOrDefault(goodsId, BigDecimal.ZERO);
            BigDecimal newQty = newQtyMap.getOrDefault(goodsId, BigDecimal.ZERO);
            int compare = newQty.compareTo(oldQty);
            if (compare > 0) {
                stockService.lockStock(
                        sale.getWarehouseId(),
                        goodsId,
                        newQty.subtract(oldQty),
                        "POS_HOLD_ADJUST",
                        sale.getId(),
                        sale.getSaleNo(),
                        operatorId
                );
            } else if (compare < 0) {
                stockService.unlockStock(
                        sale.getWarehouseId(),
                        goodsId,
                        oldQty.subtract(newQty),
                        "POS_HOLD_ADJUST",
                        sale.getId(),
                        sale.getSaleNo(),
                        operatorId
                );
            }
        }
        
        // 删除原明细
        LambdaQueryWrapper<PosSaleItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(PosSaleItem::getSaleId, id);
        saleItemMapper.delete(deleteWrapper);
        
        // 保存新明细
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (PosSaleDTO.ItemDTO itemDTO : dto.getItems()) {
            PosSaleItem item = createSaleItem(sale.getId(), sale.getWarehouseId(), itemDTO);
            saleItemMapper.insert(item);
            
            totalQty = totalQty.add(item.getQty());
            totalAmount = totalAmount.add(item.getAmount());
        }
        
        sale.setSaleTime(LocalDateTime.now());
        sale.setTotalQty(totalQty);
        sale.setTotalAmount(totalAmount);
        sale.setDiscountAmount(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO);
        sale.setReceivableAmount(totalAmount.subtract(sale.getDiscountAmount()));
        sale.setReceivedAmount(dto.getReceivedAmount() != null ? dto.getReceivedAmount() : sale.getReceivableAmount());
        sale.setChangeAmount(sale.getReceivedAmount().subtract(sale.getReceivableAmount()));
        sale.setStatus(1); // 已完成
        
        saleMapper.updateById(sale);
        
        // 保存支付记录
        if (dto.getPayments() != null && !dto.getPayments().isEmpty()) {
            for (PosSaleDTO.PaymentDTO paymentDTO : dto.getPayments()) {
                PosSalePayment payment = new PosSalePayment();
                payment.setSaleId(sale.getId());
                payment.setPaymentMethod(paymentDTO.getPaymentMethod());
                payment.setAmount(paymentDTO.getAmount());
                payment.setPaymentNo(paymentDTO.getPaymentNo());
                payment.setPaymentTime(LocalDateTime.now());
                paymentMapper.insert(payment);
            }
        }
        
        // 扣减库存
        for (Map.Entry<Long, BigDecimal> entry : newQtyMap.entrySet()) {
            BaseGoods goods = goodsMapper.selectById(entry.getKey());
            stockService.consumeLockedStock(
                    sale.getWarehouseId(),
                    entry.getKey(),
                    goods != null ? goods.getGoodsCode() : null,
                    goods != null ? goods.getGoodsName() : null,
                    entry.getValue(),
                    3, // 零售出库
                    "POS_SALE",
                    sale.getId(),
                    sale.getSaleNo(),
                    operatorId
            );
        }
        
        return sale.getId();
    }

    private String generateSaleNo() {
        String prefix = "LS" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        LambdaQueryWrapper<PosSale> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(PosSale::getSaleNo, prefix)
               .orderByDesc(PosSale::getSaleNo)
               .last("LIMIT 1");
        PosSale last = saleMapper.selectOne(wrapper);
        
        int seq = 1;
        if (last != null) {
            String lastNo = last.getSaleNo();
            seq = Integer.parseInt(lastNo.substring(prefix.length())) + 1;
        }
        
        return prefix + String.format("%04d", seq);
    }

    private PosSaleItem createSaleItem(Long saleId, Long warehouseId, PosSaleDTO.ItemDTO itemDTO) {
        BaseGoods goods = goodsMapper.selectById(itemDTO.getGoodsId());
        if (goods == null) {
            throw new BusinessException("商品不存在");
        }
        
        WmsStock stock = stockService.getStock(warehouseId, itemDTO.getGoodsId());
        BigDecimal costPrice = stock != null && stock.getCostPrice() != null ? 
                stock.getCostPrice() : (goods.getCostPrice() != null ? goods.getCostPrice() : BigDecimal.ZERO);
        
        PosSaleItem item = new PosSaleItem();
        item.setSaleId(saleId);
        item.setGoodsId(itemDTO.getGoodsId());
        item.setGoodsCode(goods.getGoodsCode());
        item.setGoodsName(goods.getGoodsName());
        item.setSpec(goods.getSpec());
        item.setQty(itemDTO.getQty());
        item.setPrice(itemDTO.getPrice());
        item.setDiscountRate(itemDTO.getDiscountRate() != null ? itemDTO.getDiscountRate() : new BigDecimal("100"));
        item.setCostPrice(costPrice);
        
        // 计算金额 = 数量 * 单价 * 折扣率 / 100
        BigDecimal amount = itemDTO.getQty().multiply(itemDTO.getPrice())
                .multiply(item.getDiscountRate()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        item.setAmount(amount);
        
        // 获取单位名称
        if (goods.getUnitId() != null) {
            BaseUnit unit = unitMapper.selectById(goods.getUnitId());
            if (unit != null) {
                item.setUnitName(unit.getUnitName());
            }
        }
        
        return item;
    }

    private void validateStock(Long warehouseId, List<PosSaleDTO.ItemDTO> items) {
        for (PosSaleDTO.ItemDTO itemDTO : items) {
            WmsStock stock = stockService.getStock(warehouseId, itemDTO.getGoodsId());
            if (stock == null || stock.getAvailableQty().compareTo(itemDTO.getQty()) < 0) {
                BaseGoods goods = goodsMapper.selectById(itemDTO.getGoodsId());
                throw new BusinessException("商品[" + (goods != null ? goods.getGoodsName() : itemDTO.getGoodsId()) + "]库存不足");
            }
        }
    }

    private void validateStockForHoldResume(Long warehouseId,
                                            Map<Long, BigDecimal> oldQtyMap,
                                            Map<Long, BigDecimal> newQtyMap) {
        Set<Long> goodsIds = new HashSet<>(newQtyMap.keySet());
        for (Long goodsId : goodsIds) {
            BigDecimal oldQty = oldQtyMap.getOrDefault(goodsId, BigDecimal.ZERO);
            BigDecimal newQty = newQtyMap.getOrDefault(goodsId, BigDecimal.ZERO);
            if (newQty.compareTo(oldQty) > 0) {
                BigDecimal needExtra = newQty.subtract(oldQty);
                WmsStock stock = stockService.getStock(warehouseId, goodsId);
                if (stock == null || stock.getAvailableQty().compareTo(needExtra) < 0) {
                    BaseGoods goods = goodsMapper.selectById(goodsId);
                    throw new BusinessException("商品[" + (goods != null ? goods.getGoodsName() : goodsId) + "]库存不足");
                }
            }
        }
    }

    private Map<Long, BigDecimal> aggregateSaleItems(List<PosSaleItem> items) {
        Map<Long, BigDecimal> result = new HashMap<>();
        for (PosSaleItem item : items) {
            result.merge(item.getGoodsId(), item.getQty(), BigDecimal::add);
        }
        return result;
    }

    private Map<Long, BigDecimal> aggregateDtoItems(List<PosSaleDTO.ItemDTO> items) {
        Map<Long, BigDecimal> result = new HashMap<>();
        for (PosSaleDTO.ItemDTO item : items) {
            result.merge(item.getGoodsId(), item.getQty(), BigDecimal::add);
        }
        return result;
    }

    private PosSaleVO convertToVO(PosSale sale) {
        PosSaleVO vo = new PosSaleVO();
        BeanUtils.copyProperties(sale, vo);
        vo.setStatusName(getStatusName(sale.getStatus()));
        return vo;
    }

    private PosSaleDetailVO convertToDetailVO(PosSale sale) {
        PosSaleDetailVO vo = new PosSaleDetailVO();
        BeanUtils.copyProperties(sale, vo);
        vo.setStatusName(getStatusName(sale.getStatus()));
        
        // 获取明细
        LambdaQueryWrapper<PosSaleItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(PosSaleItem::getSaleId, sale.getId());
        List<PosSaleItem> items = saleItemMapper.selectList(itemWrapper);
        
        vo.setItems(items.stream().map(item -> {
            PosSaleDetailVO.ItemVO itemVO = new PosSaleDetailVO.ItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList()));
        
        // 获取支付记录
        LambdaQueryWrapper<PosSalePayment> paymentWrapper = new LambdaQueryWrapper<>();
        paymentWrapper.eq(PosSalePayment::getSaleId, sale.getId());
        List<PosSalePayment> payments = paymentMapper.selectList(paymentWrapper);
        
        vo.setPayments(payments.stream().map(payment -> {
            PosSaleDetailVO.PaymentVO paymentVO = new PosSaleDetailVO.PaymentVO();
            BeanUtils.copyProperties(payment, paymentVO);
            paymentVO.setPaymentMethodName(getPaymentMethodName(payment.getPaymentMethod()));
            return paymentVO;
        }).collect(Collectors.toList()));
        
        return vo;
    }

    private String getStatusName(Integer status) {
        if (status == null) return "";
        return switch (status) {
            case 0 -> "挂单";
            case 1 -> "已完成";
            case 2 -> "已退货";
            default -> "";
        };
    }

    private String getPaymentMethodName(Integer method) {
        if (method == null) return "";
        return switch (method) {
            case 1 -> "现金";
            case 2 -> "微信";
            case 3 -> "支付宝";
            case 4 -> "银行卡";
            case 5 -> "会员储值";
            default -> "";
        };
    }
}
