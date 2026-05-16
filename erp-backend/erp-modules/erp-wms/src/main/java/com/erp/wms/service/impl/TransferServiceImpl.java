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
import com.erp.wms.domain.dto.TransferDTO;
import com.erp.wms.domain.dto.TransferQueryDTO;
import com.erp.purchase.domain.entity.WmsStock;
import com.erp.wms.domain.entity.WmsTransfer;
import com.erp.wms.domain.entity.WmsTransferItem;
import com.erp.wms.domain.vo.TransferDetailVO;
import com.erp.wms.domain.vo.TransferVO;
import com.erp.wms.mapper.WmsTransferItemMapper;
import com.erp.wms.mapper.WmsTransferMapper;
import com.erp.wms.service.ITransferService;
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
 * 调拨服务实现
 */
@Service
public class TransferServiceImpl implements ITransferService {

    private final WmsTransferMapper transferMapper;
    private final WmsTransferItemMapper transferItemMapper;
    private final BaseWarehouseMapper warehouseMapper;
    private final BaseGoodsMapper goodsMapper;
    private final BaseUnitMapper unitMapper;
    private final IWmsStockService stockService;

    public TransferServiceImpl(WmsTransferMapper transferMapper,
                               WmsTransferItemMapper transferItemMapper,
                               BaseWarehouseMapper warehouseMapper,
                               BaseGoodsMapper goodsMapper,
                               BaseUnitMapper unitMapper,
                               IWmsStockService stockService) {
        this.transferMapper = transferMapper;
        this.transferItemMapper = transferItemMapper;
        this.warehouseMapper = warehouseMapper;
        this.goodsMapper = goodsMapper;
        this.unitMapper = unitMapper;
        this.stockService = stockService;
    }

    @Override
    public PageResult<TransferVO> queryPage(TransferQueryDTO query) {
        Page<WmsTransfer> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<WmsTransfer> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getTransferNo()), 
                     WmsTransfer::getTransferNo, query.getTransferNo())
               .eq(query.getFromWarehouseId() != null, WmsTransfer::getFromWarehouseId, query.getFromWarehouseId())
               .eq(query.getToWarehouseId() != null, WmsTransfer::getToWarehouseId, query.getToWarehouseId())
               .eq(query.getStatus() != null, WmsTransfer::getStatus, query.getStatus())
               .ge(query.getStartDate() != null, WmsTransfer::getTransferDate, query.getStartDate())
               .le(query.getEndDate() != null, WmsTransfer::getTransferDate, query.getEndDate())
               .orderByDesc(WmsTransfer::getCreateTime);

        Page<WmsTransfer> result = transferMapper.selectPage(page, wrapper);
        
        List<TransferVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public TransferDetailVO getDetailById(Long id) {
        WmsTransfer transfer = transferMapper.selectById(id);
        if (transfer == null) {
            throw new BusinessException("调拨单不存在");
        }
        return convertToDetailVO(transfer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addTransfer(TransferDTO dto) {
        if (dto.getFromWarehouseId().equals(dto.getToWarehouseId())) {
            throw new BusinessException("调出仓库和调入仓库不能相同");
        }
        
        BaseWarehouse fromWarehouse = warehouseMapper.selectById(dto.getFromWarehouseId());
        BaseWarehouse toWarehouse = warehouseMapper.selectById(dto.getToWarehouseId());
        if (fromWarehouse == null || toWarehouse == null) {
            throw new BusinessException("仓库不存在");
        }
        
        WmsTransfer transfer = new WmsTransfer();
        transfer.setTransferNo(generateTransferNo());
        transfer.setFromWarehouseId(dto.getFromWarehouseId());
        transfer.setFromWarehouseName(fromWarehouse.getWarehouseName());
        transfer.setToWarehouseId(dto.getToWarehouseId());
        transfer.setToWarehouseName(toWarehouse.getWarehouseName());
        transfer.setTransferDate(dto.getTransferDate());
        transfer.setTransferReason(dto.getTransferReason());
        transfer.setStatus(0); // 草稿
        transfer.setOperatorId(SecurityUtils.getUserId());
        transfer.setOperatorName(SecurityUtils.getUsername());
        transfer.setRemark(dto.getRemark());
        
        transferMapper.insert(transfer);
        
        // 保存明细并计算总数量和总金额
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (TransferDTO.ItemDTO itemDTO : dto.getItems()) {
            WmsTransferItem item = createTransferItem(transfer.getId(), 
                    dto.getFromWarehouseId(), itemDTO);
            transferItemMapper.insert(item);
            
            totalQty = totalQty.add(item.getTransferQty());
            totalAmount = totalAmount.add(item.getAmount() != null ? item.getAmount() : BigDecimal.ZERO);
        }
        
        transfer.setTotalQty(totalQty);
        transfer.setTotalAmount(totalAmount);
        transferMapper.updateById(transfer);
        
        return transfer.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTransfer(TransferDTO dto) {
        WmsTransfer transfer = transferMapper.selectById(dto.getId());
        if (transfer == null) {
            throw new BusinessException("调拨单不存在");
        }
        if (transfer.getStatus() != 0) {
            throw new BusinessException("只有草稿状态可以编辑");
        }
        
        if (dto.getFromWarehouseId().equals(dto.getToWarehouseId())) {
            throw new BusinessException("调出仓库和调入仓库不能相同");
        }
        
        BaseWarehouse fromWarehouse = warehouseMapper.selectById(dto.getFromWarehouseId());
        BaseWarehouse toWarehouse = warehouseMapper.selectById(dto.getToWarehouseId());
        
        transfer.setFromWarehouseId(dto.getFromWarehouseId());
        transfer.setFromWarehouseName(fromWarehouse.getWarehouseName());
        transfer.setToWarehouseId(dto.getToWarehouseId());
        transfer.setToWarehouseName(toWarehouse.getWarehouseName());
        transfer.setTransferDate(dto.getTransferDate());
        transfer.setTransferReason(dto.getTransferReason());
        transfer.setRemark(dto.getRemark());
        
        // 删除原明细
        LambdaQueryWrapper<WmsTransferItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(WmsTransferItem::getTransferId, dto.getId());
        transferItemMapper.delete(deleteWrapper);
        
        // 保存新明细
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (TransferDTO.ItemDTO itemDTO : dto.getItems()) {
            WmsTransferItem item = createTransferItem(transfer.getId(), 
                    dto.getFromWarehouseId(), itemDTO);
            transferItemMapper.insert(item);
            
            totalQty = totalQty.add(item.getTransferQty());
            totalAmount = totalAmount.add(item.getAmount() != null ? item.getAmount() : BigDecimal.ZERO);
        }
        
        transfer.setTotalQty(totalQty);
        transfer.setTotalAmount(totalAmount);
        transferMapper.updateById(transfer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTransfer(Long id) {
        WmsTransfer transfer = transferMapper.selectById(id);
        if (transfer == null) {
            throw new BusinessException("调拨单不存在");
        }
        if (transfer.getStatus() != 0) {
            throw new BusinessException("只有草稿状态可以删除");
        }
        
        // 删除明细
        LambdaQueryWrapper<WmsTransferItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(WmsTransferItem::getTransferId, id);
        transferItemMapper.delete(deleteWrapper);
        
        transferMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAudit(Long id) {
        WmsTransfer transfer = transferMapper.selectById(id);
        if (transfer == null) {
            throw new BusinessException("调拨单不存在");
        }
        if (transfer.getStatus() != 0) {
            throw new BusinessException("只有草稿状态可以提交审核");
        }
        
        // 验证库存是否充足
        validateStock(transfer);
        
        transfer.setStatus(1); // 待审核
        transferMapper.updateById(transfer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditTransfer(Long id, Boolean passed, String remark) {
        WmsTransfer transfer = transferMapper.selectById(id);
        if (transfer == null) {
            throw new BusinessException("调拨单不存在");
        }
        if (transfer.getStatus() != 1) {
            throw new BusinessException("只有待审核状态可以审核");
        }
        
        transfer.setAuditUserId(SecurityUtils.getUserId());
        transfer.setAuditUserName(SecurityUtils.getUsername());
        transfer.setAuditTime(LocalDateTime.now());
        transfer.setAuditRemark(remark);
        
        if (passed) {
            transfer.setStatus(2); // 已审核
        } else {
            transfer.setStatus(0); // 驳回到草稿
        }
        
        transferMapper.updateById(transfer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOut(Long id) {
        WmsTransfer transfer = transferMapper.selectById(id);
        if (transfer == null) {
            throw new BusinessException("调拨单不存在");
        }
        if (transfer.getStatus() != 2) {
            throw new BusinessException("只有已审核状态可以调出确认");
        }
        
        // 获取明细
        LambdaQueryWrapper<WmsTransferItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WmsTransferItem::getTransferId, id);
        List<WmsTransferItem> items = transferItemMapper.selectList(wrapper);
        
        Long operatorId = SecurityUtils.getUserId();
        
        // 减少调出仓库库存
        for (WmsTransferItem item : items) {
            stockService.decreaseStock(
                    transfer.getFromWarehouseId(),
                    item.getGoodsId(),
                    item.getGoodsCode(),
                    item.getGoodsName(),
                    item.getTransferQty(),
                    6, // 调拨出
                    "TRANSFER",
                    transfer.getId(),
                    transfer.getTransferNo(),
                    operatorId
            );
            
            // 更新实际调出数量
            item.setActualOutQty(item.getTransferQty());
            transferItemMapper.updateById(item);
        }
        
        transfer.setStatus(3); // 调出中
        transfer.setOutTime(LocalDateTime.now());
        transfer.setOutUserId(operatorId);
        transfer.setOutUserName(SecurityUtils.getUsername());
        transferMapper.updateById(transfer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmIn(Long id) {
        WmsTransfer transfer = transferMapper.selectById(id);
        if (transfer == null) {
            throw new BusinessException("调拨单不存在");
        }
        if (transfer.getStatus() != 3) {
            throw new BusinessException("只有调出中状态可以调入确认");
        }
        
        // 获取明细
        LambdaQueryWrapper<WmsTransferItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WmsTransferItem::getTransferId, id);
        List<WmsTransferItem> items = transferItemMapper.selectList(wrapper);
        
        Long operatorId = SecurityUtils.getUserId();
        
        // 增加调入仓库库存
        for (WmsTransferItem item : items) {
            stockService.increaseStock(
                    transfer.getToWarehouseId(),
                    item.getGoodsId(),
                    item.getGoodsCode(),
                    item.getGoodsName(),
                    item.getActualOutQty(), // 使用实际调出数量
                    item.getCostPrice(),
                    5, // 调拨入
                    "TRANSFER",
                    transfer.getId(),
                    transfer.getTransferNo(),
                    operatorId
            );
            
            // 更新实际调入数量
            item.setActualInQty(item.getActualOutQty());
            transferItemMapper.updateById(item);
        }
        
        transfer.setStatus(4); // 已完成
        transfer.setInTime(LocalDateTime.now());
        transfer.setInUserId(operatorId);
        transfer.setInUserName(SecurityUtils.getUsername());
        transferMapper.updateById(transfer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelTransfer(Long id) {
        WmsTransfer transfer = transferMapper.selectById(id);
        if (transfer == null) {
            throw new BusinessException("调拨单不存在");
        }
        if (transfer.getStatus() >= 3) {
            throw new BusinessException("调出中或已完成的调拨单不能取消");
        }
        
        transfer.setStatus(5); // 已取消
        transferMapper.updateById(transfer);
    }

    private String generateTransferNo() {
        String prefix = "DB" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        LambdaQueryWrapper<WmsTransfer> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(WmsTransfer::getTransferNo, prefix)
               .orderByDesc(WmsTransfer::getTransferNo)
               .last("LIMIT 1");
        WmsTransfer last = transferMapper.selectOne(wrapper);
        
        int seq = 1;
        if (last != null) {
            String lastNo = last.getTransferNo();
            seq = Integer.parseInt(lastNo.substring(prefix.length())) + 1;
        }
        
        return prefix + String.format("%04d", seq);
    }

    private WmsTransferItem createTransferItem(Long transferId, Long fromWarehouseId, 
                                               TransferDTO.ItemDTO itemDTO) {
        BaseGoods goods = goodsMapper.selectById(itemDTO.getGoodsId());
        if (goods == null) {
            throw new BusinessException("商品不存在");
        }
        
        WmsStock stock = stockService.getStock(fromWarehouseId, itemDTO.getGoodsId());
        BigDecimal costPrice = stock != null && stock.getCostPrice() != null ? 
                stock.getCostPrice() : (goods.getCostPrice() != null ? goods.getCostPrice() : BigDecimal.ZERO);
        
        WmsTransferItem item = new WmsTransferItem();
        item.setTransferId(transferId);
        item.setGoodsId(itemDTO.getGoodsId());
        item.setGoodsCode(goods.getGoodsCode());
        item.setGoodsName(goods.getGoodsName());
        item.setSpec(goods.getSpec());
        item.setTransferQty(itemDTO.getTransferQty());
        item.setActualOutQty(BigDecimal.ZERO);
        item.setActualInQty(BigDecimal.ZERO);
        item.setCostPrice(costPrice);
        item.setAmount(itemDTO.getTransferQty().multiply(costPrice));
        item.setRemark(itemDTO.getRemark());
        
        // 获取单位名称
        if (goods.getUnitId() != null) {
            BaseUnit unit = unitMapper.selectById(goods.getUnitId());
            if (unit != null) {
                item.setUnitName(unit.getUnitName());
            }
        }
        
        return item;
    }

    private void validateStock(WmsTransfer transfer) {
        LambdaQueryWrapper<WmsTransferItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WmsTransferItem::getTransferId, transfer.getId());
        List<WmsTransferItem> items = transferItemMapper.selectList(wrapper);
        
        for (WmsTransferItem item : items) {
            WmsStock stock = stockService.getStock(transfer.getFromWarehouseId(), item.getGoodsId());
            if (stock == null || stock.getAvailableQty().compareTo(item.getTransferQty()) < 0) {
                throw new BusinessException("商品[" + item.getGoodsName() + "]库存不足");
            }
        }
    }

    private TransferVO convertToVO(WmsTransfer transfer) {
        TransferVO vo = new TransferVO();
        BeanUtils.copyProperties(transfer, vo);
        vo.setStatusName(getStatusName(transfer.getStatus()));
        return vo;
    }

    private TransferDetailVO convertToDetailVO(WmsTransfer transfer) {
        TransferDetailVO vo = new TransferDetailVO();
        BeanUtils.copyProperties(transfer, vo);
        vo.setStatusName(getStatusName(transfer.getStatus()));
        
        // 获取明细
        LambdaQueryWrapper<WmsTransferItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WmsTransferItem::getTransferId, transfer.getId());
        List<WmsTransferItem> items = transferItemMapper.selectList(wrapper);
        
        vo.setItems(items.stream().map(item -> {
            TransferDetailVO.ItemVO itemVO = new TransferDetailVO.ItemVO();
            BeanUtils.copyProperties(item, itemVO);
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
            case 3 -> "调出中";
            case 4 -> "已完成";
            case 5 -> "已取消";
            default -> "";
        };
    }
}
