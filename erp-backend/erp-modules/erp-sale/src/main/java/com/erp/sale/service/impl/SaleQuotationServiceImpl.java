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
import com.erp.sale.domain.dto.SaleQuotationDTO;
import com.erp.sale.domain.dto.SaleQuotationQueryDTO;
import com.erp.sale.domain.entity.SaleQuotation;
import com.erp.sale.domain.entity.SaleQuotationItem;
import com.erp.sale.domain.entity.SaleOrder;
import com.erp.sale.domain.entity.SaleOrderItem;
import com.erp.sale.domain.vo.SaleQuotationDetailVO;
import com.erp.sale.domain.vo.SaleQuotationVO;
import com.erp.sale.mapper.SaleOrderItemMapper;
import com.erp.sale.mapper.SaleOrderMapper;
import com.erp.sale.mapper.SaleQuotationItemMapper;
import com.erp.sale.mapper.SaleQuotationMapper;
import com.erp.sale.service.ISaleQuotationService;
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
 * 销售报价服务实现
 */
@Service
public class SaleQuotationServiceImpl implements ISaleQuotationService {

    private final SaleQuotationMapper quotationMapper;
    private final SaleQuotationItemMapper quotationItemMapper;
    private final SaleOrderMapper orderMapper;
    private final SaleOrderItemMapper orderItemMapper;
    private final BaseCustomerMapper customerMapper;
    private final BaseGoodsMapper goodsMapper;
    private final BaseUnitMapper unitMapper;

    public SaleQuotationServiceImpl(SaleQuotationMapper quotationMapper,
                                    SaleQuotationItemMapper quotationItemMapper,
                                    SaleOrderMapper orderMapper,
                                    SaleOrderItemMapper orderItemMapper,
                                    BaseCustomerMapper customerMapper,
                                    BaseGoodsMapper goodsMapper,
                                    BaseUnitMapper unitMapper) {
        this.quotationMapper = quotationMapper;
        this.quotationItemMapper = quotationItemMapper;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.customerMapper = customerMapper;
        this.goodsMapper = goodsMapper;
        this.unitMapper = unitMapper;
    }

    @Override
    public PageResult<SaleQuotationVO> queryPage(SaleQuotationQueryDTO query) {
        Page<SaleQuotation> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<SaleQuotation> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getQuotationNo()), SaleQuotation::getQuotationNo, query.getQuotationNo())
               .eq(query.getCustomerId() != null, SaleQuotation::getCustomerId, query.getCustomerId())
               .eq(query.getSalesmanId() != null, SaleQuotation::getSalesmanId, query.getSalesmanId())
               .eq(query.getStatus() != null, SaleQuotation::getStatus, query.getStatus())
               .ge(query.getStartDate() != null, SaleQuotation::getQuotationDate, query.getStartDate())
               .le(query.getEndDate() != null, SaleQuotation::getQuotationDate, query.getEndDate())
               .orderByDesc(SaleQuotation::getCreateTime);

        Page<SaleQuotation> result = quotationMapper.selectPage(page, wrapper);
        
        List<SaleQuotationVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public SaleQuotationDetailVO getDetailById(Long id) {
        SaleQuotation quotation = quotationMapper.selectById(id);
        if (quotation == null) {
            throw new BusinessException("报价单不存在");
        }
        return convertToDetailVO(quotation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addQuotation(SaleQuotationDTO dto) {
        BaseCustomer customer = customerMapper.selectById(dto.getCustomerId());
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }
        
        SaleQuotation quotation = new SaleQuotation();
        quotation.setQuotationNo(generateQuotationNo());
        quotation.setCustomerId(dto.getCustomerId());
        quotation.setCustomerName(customer.getCustomerName());
        quotation.setQuotationDate(dto.getQuotationDate());
        quotation.setValidDate(dto.getValidDate());
        quotation.setSalesmanId(dto.getSalesmanId() != null ? dto.getSalesmanId() : SecurityUtils.getUserId());
        quotation.setStatus(0); // 草稿
        quotation.setRemark(dto.getRemark());
        
        // 计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SaleQuotationDTO.ItemDTO item : dto.getItems()) {
            totalAmount = totalAmount.add(item.getQty().multiply(item.getPrice()));
        }
        quotation.setTotalAmount(totalAmount);
        
        quotationMapper.insert(quotation);
        
        // 保存明细
        saveQuotationItems(quotation.getId(), dto.getItems());
        
        return quotation.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQuotation(Long id, SaleQuotationDTO dto) {
        SaleQuotation quotation = quotationMapper.selectById(id);
        if (quotation == null) {
            throw new BusinessException("报价单不存在");
        }
        if (quotation.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的报价单可以修改");
        }
        
        BaseCustomer customer = customerMapper.selectById(dto.getCustomerId());
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }
        
        quotation.setCustomerId(dto.getCustomerId());
        quotation.setCustomerName(customer.getCustomerName());
        quotation.setQuotationDate(dto.getQuotationDate());
        quotation.setValidDate(dto.getValidDate());
        quotation.setSalesmanId(dto.getSalesmanId());
        quotation.setRemark(dto.getRemark());
        
        // 计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SaleQuotationDTO.ItemDTO item : dto.getItems()) {
            totalAmount = totalAmount.add(item.getQty().multiply(item.getPrice()));
        }
        quotation.setTotalAmount(totalAmount);
        
        quotationMapper.updateById(quotation);
        
        // 删除旧明细，保存新明细
        LambdaQueryWrapper<SaleQuotationItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(SaleQuotationItem::getQuotationId, id);
        quotationItemMapper.delete(deleteWrapper);
        
        saveQuotationItems(id, dto.getItems());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteQuotation(Long id) {
        SaleQuotation quotation = quotationMapper.selectById(id);
        if (quotation == null) {
            throw new BusinessException("报价单不存在");
        }
        if (quotation.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的报价单可以删除");
        }
        
        // 删除明细
        LambdaQueryWrapper<SaleQuotationItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(SaleQuotationItem::getQuotationId, id);
        quotationItemMapper.delete(deleteWrapper);
        
        quotationMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendQuotation(Long id) {
        SaleQuotation quotation = quotationMapper.selectById(id);
        if (quotation == null) {
            throw new BusinessException("报价单不存在");
        }
        if (quotation.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的报价单可以发送");
        }
        
        quotation.setStatus(1); // 已发送
        quotationMapper.updateById(quotation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmQuotation(Long id) {
        SaleQuotation quotation = quotationMapper.selectById(id);
        if (quotation == null) {
            throw new BusinessException("报价单不存在");
        }
        if (quotation.getStatus() != 1) {
            throw new BusinessException("只有已发送状态的报价单可以确认");
        }
        
        quotation.setStatus(2); // 已确认
        quotationMapper.updateById(quotation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long toOrder(Long id) {
        SaleQuotation quotation = quotationMapper.selectById(id);
        if (quotation == null) {
            throw new BusinessException("报价单不存在");
        }
        if (quotation.getStatus() != 2) {
            throw new BusinessException("只有已确认状态的报价单可以转订单");
        }
        
        // 获取报价明细
        LambdaQueryWrapper<SaleQuotationItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleQuotationItem::getQuotationId, id);
        List<SaleQuotationItem> items = quotationItemMapper.selectList(wrapper);
        
        // 创建销售订单
        SaleOrder order = new SaleOrder();
        order.setOrderNo(generateOrderNo());
        order.setQuotationId(id);
        order.setCustomerId(quotation.getCustomerId());
        order.setCustomerName(quotation.getCustomerName());
        order.setOrderDate(LocalDate.now());
        order.setSalesmanId(quotation.getSalesmanId());
        order.setStatus(0); // 草稿
        order.setPaymentStatus(0);
        order.setOperatorId(SecurityUtils.getUserId());
        order.setDiscountRate(BigDecimal.ZERO);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setReceivedAmount(BigDecimal.ZERO);
        
        // 计算总数量和总金额
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SaleQuotationItem item : items) {
            totalQty = totalQty.add(item.getQty());
            totalAmount = totalAmount.add(item.getAmount());
        }
        order.setTotalQty(totalQty);
        order.setTotalAmount(totalAmount);
        order.setReceivableAmount(totalAmount);
        
        orderMapper.insert(order);
        
        // 创建订单明细
        for (SaleQuotationItem qItem : items) {
            SaleOrderItem oItem = new SaleOrderItem();
            oItem.setOrderId(order.getId());
            oItem.setGoodsId(qItem.getGoodsId());
            oItem.setGoodsCode(qItem.getGoodsCode());
            oItem.setGoodsName(qItem.getGoodsName());
            oItem.setSpec(qItem.getSpec());
            oItem.setUnitName(qItem.getUnitName());
            oItem.setOrderQty(qItem.getQty());
            oItem.setDeliveredQty(BigDecimal.ZERO);
            oItem.setPrice(qItem.getPrice());
            oItem.setDiscountRate(BigDecimal.ZERO);
            oItem.setAmount(qItem.getAmount());
            oItem.setTaxRate(BigDecimal.ZERO);
            oItem.setRemark(qItem.getRemark());
            orderItemMapper.insert(oItem);
        }
        
        // 更新报价单状态
        quotation.setStatus(4); // 已转订单
        quotationMapper.updateById(quotation);
        
        return order.getId();
    }

    private String generateQuotationNo() {
        String prefix = "XSBJ" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        LambdaQueryWrapper<SaleQuotation> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(SaleQuotation::getQuotationNo, prefix)
               .orderByDesc(SaleQuotation::getQuotationNo)
               .last("LIMIT 1");
        SaleQuotation last = quotationMapper.selectOne(wrapper);
        
        int seq = 1;
        if (last != null) {
            String lastNo = last.getQuotationNo();
            seq = Integer.parseInt(lastNo.substring(prefix.length())) + 1;
        }
        
        return prefix + String.format("%04d", seq);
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

    private void saveQuotationItems(Long quotationId, List<SaleQuotationDTO.ItemDTO> items) {
        for (SaleQuotationDTO.ItemDTO itemDTO : items) {
            BaseGoods goods = goodsMapper.selectById(itemDTO.getGoodsId());
            if (goods == null) {
                throw new BusinessException("商品不存在：" + itemDTO.getGoodsId());
            }
            
            SaleQuotationItem item = new SaleQuotationItem();
            item.setQuotationId(quotationId);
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
            
            item.setQty(itemDTO.getQty());
            item.setPrice(itemDTO.getPrice());
            item.setAmount(item.getQty().multiply(item.getPrice()));
            item.setRemark(itemDTO.getRemark());
            
            quotationItemMapper.insert(item);
        }
    }

    private SaleQuotationVO convertToVO(SaleQuotation quotation) {
        SaleQuotationVO vo = new SaleQuotationVO();
        BeanUtils.copyProperties(quotation, vo);
        vo.setStatusName(getStatusName(quotation.getStatus()));
        return vo;
    }

    private SaleQuotationDetailVO convertToDetailVO(SaleQuotation quotation) {
        SaleQuotationDetailVO vo = new SaleQuotationDetailVO();
        BeanUtils.copyProperties(quotation, vo);
        vo.setStatusName(getStatusName(quotation.getStatus()));
        
        // 获取明细
        LambdaQueryWrapper<SaleQuotationItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleQuotationItem::getQuotationId, quotation.getId());
        List<SaleQuotationItem> items = quotationItemMapper.selectList(wrapper);
        
        vo.setItems(items.stream().map(item -> {
            SaleQuotationDetailVO.ItemVO itemVO = new SaleQuotationDetailVO.ItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList()));
        
        return vo;
    }

    private String getStatusName(Integer status) {
        if (status == null) return "";
        return switch (status) {
            case 0 -> "草稿";
            case 1 -> "已发送";
            case 2 -> "已确认";
            case 3 -> "已失效";
            case 4 -> "已转订单";
            default -> "";
        };
    }
}
