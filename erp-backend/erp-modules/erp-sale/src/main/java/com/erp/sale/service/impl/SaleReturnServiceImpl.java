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
import com.erp.sale.domain.dto.SaleReturnDTO;
import com.erp.sale.domain.dto.SaleReturnQueryDTO;
import com.erp.sale.domain.entity.SaleReturn;
import com.erp.sale.domain.entity.SaleReturnItem;
import com.erp.sale.domain.vo.SaleReturnDetailVO;
import com.erp.sale.domain.vo.SaleReturnVO;
import com.erp.sale.mapper.SaleReturnItemMapper;
import com.erp.sale.mapper.SaleReturnMapper;
import com.erp.sale.service.IReceivableService;
import com.erp.sale.service.ISaleReturnService;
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
 * 销售退货服务实现
 */
@Service
public class SaleReturnServiceImpl implements ISaleReturnService {

    private final SaleReturnMapper returnMapper;
    private final SaleReturnItemMapper returnItemMapper;
    private final BaseCustomerMapper customerMapper;
    private final BaseWarehouseMapper warehouseMapper;
    private final BaseGoodsMapper goodsMapper;
    private final BaseUnitMapper unitMapper;
    private final ISaleStockService stockService;
    private final IReceivableService receivableService;

    public SaleReturnServiceImpl(SaleReturnMapper returnMapper,
                                 SaleReturnItemMapper returnItemMapper,
                                 BaseCustomerMapper customerMapper,
                                 BaseWarehouseMapper warehouseMapper,
                                 BaseGoodsMapper goodsMapper,
                                 BaseUnitMapper unitMapper,
                                 ISaleStockService stockService,
                                 IReceivableService receivableService) {
        this.returnMapper = returnMapper;
        this.returnItemMapper = returnItemMapper;
        this.customerMapper = customerMapper;
        this.warehouseMapper = warehouseMapper;
        this.goodsMapper = goodsMapper;
        this.unitMapper = unitMapper;
        this.stockService = stockService;
        this.receivableService = receivableService;
    }

    @Override
    public PageResult<SaleReturnVO> queryPage(SaleReturnQueryDTO query) {
        Page<SaleReturn> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<SaleReturn> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getReturnNo()), SaleReturn::getReturnNo, query.getReturnNo())
               .eq(query.getCustomerId() != null, SaleReturn::getCustomerId, query.getCustomerId())
               .eq(query.getWarehouseId() != null, SaleReturn::getWarehouseId, query.getWarehouseId())
               .eq(query.getStatus() != null, SaleReturn::getStatus, query.getStatus())
               .ge(query.getStartDate() != null, SaleReturn::getReturnDate, query.getStartDate())
               .le(query.getEndDate() != null, SaleReturn::getReturnDate, query.getEndDate())
               .orderByDesc(SaleReturn::getCreateTime);

        Page<SaleReturn> result = returnMapper.selectPage(page, wrapper);
        
        List<SaleReturnVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public SaleReturnDetailVO getDetailById(Long id) {
        SaleReturn saleReturn = returnMapper.selectById(id);
        if (saleReturn == null) {
            throw new BusinessException("退货单不存在");
        }
        return convertToDetailVO(saleReturn);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addReturn(SaleReturnDTO dto) {
        // 获取客户信息
        BaseCustomer customer = customerMapper.selectById(dto.getCustomerId());
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }
        
        // 获取仓库信息
        BaseWarehouse warehouse = warehouseMapper.selectById(dto.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }
        
        SaleReturn saleReturn = new SaleReturn();
        saleReturn.setReturnNo(generateReturnNo());
        saleReturn.setDeliveryId(dto.getDeliveryId());
        saleReturn.setCustomerId(dto.getCustomerId());
        saleReturn.setCustomerName(customer.getCustomerName());
        saleReturn.setWarehouseId(dto.getWarehouseId());
        saleReturn.setReturnDate(dto.getReturnDate());
        saleReturn.setReturnReason(dto.getReturnReason());
        saleReturn.setQualityStatus(dto.getQualityStatus() != null ? dto.getQualityStatus() : 1);
        saleReturn.setStatus(0); // 草稿
        saleReturn.setOperatorId(SecurityUtils.getUserId());
        saleReturn.setRemark(dto.getRemark());
        
        // 计算总数量和总金额
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SaleReturnDTO.ItemDTO item : dto.getItems()) {
            totalQty = totalQty.add(item.getReturnQty());
            BigDecimal price = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;
            totalAmount = totalAmount.add(item.getReturnQty().multiply(price));
        }
        saleReturn.setTotalQty(totalQty);
        saleReturn.setTotalAmount(totalAmount);
        
        returnMapper.insert(saleReturn);
        
        // 保存明细
        saveReturnItems(saleReturn.getId(), dto.getItems());
        
        return saleReturn.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReturn(Long id) {
        SaleReturn saleReturn = returnMapper.selectById(id);
        if (saleReturn == null) {
            throw new BusinessException("退货单不存在");
        }
        if (saleReturn.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的退货单可以确认");
        }
        
        // 获取退货明细
        LambdaQueryWrapper<SaleReturnItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleReturnItem::getReturnId, id);
        List<SaleReturnItem> items = returnItemMapper.selectList(wrapper);
        
        Long operatorId = SecurityUtils.getUserId();
        
        // 增加库存
        for (SaleReturnItem item : items) {
            stockService.increaseStock(
                    saleReturn.getWarehouseId(),
                    item.getGoodsId(),
                    item.getGoodsCode(),
                    item.getGoodsName(),
                    item.getReturnQty(),
                    item.getPrice(),
                    "SALE_RETURN",
                    saleReturn.getId(),
                    saleReturn.getReturnNo(),
                    operatorId
            );
        }
        
        // 冲减应收账款
        receivableService.reduceReceivable(
                saleReturn.getCustomerId(),
                saleReturn.getCustomerName(),
                "SALE_RETURN",
                saleReturn.getId(),
                saleReturn.getReturnNo(),
                saleReturn.getReturnDate(),
                saleReturn.getTotalAmount()
        );
        
        // 更新退货单状态
        saleReturn.setStatus(1); // 已确认
        returnMapper.updateById(saleReturn);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReturn(Long id) {
        SaleReturn saleReturn = returnMapper.selectById(id);
        if (saleReturn == null) {
            throw new BusinessException("退货单不存在");
        }
        if (saleReturn.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的退货单可以删除");
        }
        
        // 删除明细
        LambdaQueryWrapper<SaleReturnItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(SaleReturnItem::getReturnId, id);
        returnItemMapper.delete(deleteWrapper);
        
        returnMapper.deleteById(id);
    }

    private String generateReturnNo() {
        String prefix = "XSTH" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        LambdaQueryWrapper<SaleReturn> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(SaleReturn::getReturnNo, prefix)
               .orderByDesc(SaleReturn::getReturnNo)
               .last("LIMIT 1");
        SaleReturn last = returnMapper.selectOne(wrapper);
        
        int seq = 1;
        if (last != null) {
            String lastNo = last.getReturnNo();
            seq = Integer.parseInt(lastNo.substring(prefix.length())) + 1;
        }
        
        return prefix + String.format("%04d", seq);
    }

    private void saveReturnItems(Long returnId, List<SaleReturnDTO.ItemDTO> items) {
        for (SaleReturnDTO.ItemDTO itemDTO : items) {
            BaseGoods goods = goodsMapper.selectById(itemDTO.getGoodsId());
            if (goods == null) {
                throw new BusinessException("商品不存在：" + itemDTO.getGoodsId());
            }
            
            SaleReturnItem item = new SaleReturnItem();
            item.setReturnId(returnId);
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
            
            item.setReturnQty(itemDTO.getReturnQty());
            item.setPrice(itemDTO.getPrice() != null ? itemDTO.getPrice() : BigDecimal.ZERO);
            item.setAmount(item.getReturnQty().multiply(item.getPrice()));
            item.setReturnReason(itemDTO.getReturnReason());
            
            returnItemMapper.insert(item);
        }
    }

    private SaleReturnVO convertToVO(SaleReturn saleReturn) {
        SaleReturnVO vo = new SaleReturnVO();
        BeanUtils.copyProperties(saleReturn, vo);
        vo.setStatusName(getStatusName(saleReturn.getStatus()));
        vo.setQualityStatusName(getQualityStatusName(saleReturn.getQualityStatus()));
        
        // 获取仓库名称
        if (saleReturn.getWarehouseId() != null) {
            BaseWarehouse warehouse = warehouseMapper.selectById(saleReturn.getWarehouseId());
            if (warehouse != null) {
                vo.setWarehouseName(warehouse.getWarehouseName());
            }
        }
        
        return vo;
    }

    private SaleReturnDetailVO convertToDetailVO(SaleReturn saleReturn) {
        SaleReturnDetailVO vo = new SaleReturnDetailVO();
        BeanUtils.copyProperties(saleReturn, vo);
        vo.setStatusName(getStatusName(saleReturn.getStatus()));
        vo.setQualityStatusName(getQualityStatusName(saleReturn.getQualityStatus()));
        
        // 获取仓库名称
        if (saleReturn.getWarehouseId() != null) {
            BaseWarehouse warehouse = warehouseMapper.selectById(saleReturn.getWarehouseId());
            if (warehouse != null) {
                vo.setWarehouseName(warehouse.getWarehouseName());
            }
        }
        
        // 获取明细
        LambdaQueryWrapper<SaleReturnItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleReturnItem::getReturnId, saleReturn.getId());
        List<SaleReturnItem> items = returnItemMapper.selectList(wrapper);
        
        vo.setItems(items.stream().map(item -> {
            SaleReturnDetailVO.ItemVO itemVO = new SaleReturnDetailVO.ItemVO();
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

    private String getQualityStatusName(Integer status) {
        if (status == null) return "";
        return switch (status) {
            case 1 -> "合格";
            case 2 -> "不合格";
            default -> "";
        };
    }
}
