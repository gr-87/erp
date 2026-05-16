package com.erp.pos.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.base.domain.entity.BaseWarehouse;
import com.erp.base.mapper.BaseWarehouseMapper;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.framework.security.SecurityUtils;
import com.erp.pos.domain.dto.ShiftDTO;
import com.erp.pos.domain.dto.ShiftQueryDTO;
import com.erp.pos.domain.entity.PosSale;
import com.erp.pos.domain.entity.PosSalePayment;
import com.erp.pos.domain.vo.ShiftVO;
import com.erp.pos.domain.entity.PosShift;
import com.erp.pos.mapper.PosSaleMapper;
import com.erp.pos.mapper.PosSalePaymentMapper;
import com.erp.pos.mapper.PosShiftMapper;
import com.erp.pos.service.IShiftService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 交班服务实现
 */
@Service
public class ShiftServiceImpl implements IShiftService {

    private final PosShiftMapper shiftMapper;
    private final PosSaleMapper saleMapper;
    private final PosSalePaymentMapper paymentMapper;
    private final BaseWarehouseMapper warehouseMapper;

    public ShiftServiceImpl(PosShiftMapper shiftMapper,
                            PosSaleMapper saleMapper,
                            PosSalePaymentMapper paymentMapper,
                            BaseWarehouseMapper warehouseMapper) {
        this.shiftMapper = shiftMapper;
        this.saleMapper = saleMapper;
        this.paymentMapper = paymentMapper;
        this.warehouseMapper = warehouseMapper;
    }

    @Override
    public PageResult<ShiftVO> queryPage(ShiftQueryDTO query) {
        Page<PosShift> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<PosShift> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getWarehouseId() != null, PosShift::getWarehouseId, query.getWarehouseId())
               .eq(query.getCashierId() != null, PosShift::getCashierId, query.getCashierId())
               .eq(query.getStatus() != null, PosShift::getStatus, query.getStatus())
               .ge(query.getStartDate() != null, PosShift::getStartTime, 
                       query.getStartDate() != null ? query.getStartDate().atStartOfDay() : null)
               .le(query.getEndDate() != null, PosShift::getStartTime,
                       query.getEndDate() != null ? query.getEndDate().plusDays(1).atStartOfDay() : null)
               .orderByDesc(PosShift::getCreateTime);

        Page<PosShift> result = shiftMapper.selectPage(page, wrapper);
        
        List<ShiftVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public ShiftVO getById(Long id) {
        PosShift shift = shiftMapper.selectById(id);
        if (shift == null) {
            throw new BusinessException("交班记录不存在");
        }
        return convertToVO(shift);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long startShift(ShiftDTO dto) {
        // 检查是否有未交班的班次
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<PosShift> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(PosShift::getCashierId, userId)
                   .eq(PosShift::getWarehouseId, dto.getWarehouseId())
                   .eq(PosShift::getStatus, 0);
        PosShift existingShift = shiftMapper.selectOne(checkWrapper);
        if (existingShift != null) {
            throw new BusinessException("您有未交班的班次，请先交班");
        }
        
        BaseWarehouse warehouse = warehouseMapper.selectById(dto.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException("门店不存在");
        }
        
        PosShift shift = new PosShift();
        shift.setShiftNo(generateShiftNo());
        shift.setWarehouseId(dto.getWarehouseId());
        shift.setWarehouseName(warehouse.getWarehouseName());
        shift.setCashierId(userId);
        shift.setCashierName(SecurityUtils.getUsername());
        shift.setStartTime(LocalDateTime.now());
        shift.setOpeningAmount(dto.getOpeningAmount() != null ? dto.getOpeningAmount() : BigDecimal.ZERO);
        shift.setSaleAmount(BigDecimal.ZERO);
        shift.setReturnAmount(BigDecimal.ZERO);
        shift.setCashAmount(BigDecimal.ZERO);
        shift.setActualAmount(BigDecimal.ZERO);
        shift.setDifference(BigDecimal.ZERO);
        shift.setSaleCount(0);
        shift.setReturnCount(0);
        shift.setStatus(0); // 进行中
        shift.setRemark(dto.getRemark());
        
        shiftMapper.insert(shift);
        
        return shift.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void endShift(Long id, ShiftDTO dto) {
        PosShift shift = shiftMapper.selectById(id);
        if (shift == null) {
            throw new BusinessException("交班记录不存在");
        }
        if (shift.getStatus() != 0) {
            throw new BusinessException("该班次已交班");
        }
        
        // 统计班次期间的销售数据
        calculateShiftData(shift);
        
        shift.setEndTime(LocalDateTime.now());
        shift.setActualAmount(dto.getActualAmount() != null ? dto.getActualAmount() : BigDecimal.ZERO);
        // 差异 = 期初 + 现金收款 - 实际现金
        shift.setDifference(shift.getOpeningAmount().add(shift.getCashAmount()).subtract(shift.getActualAmount()));
        shift.setStatus(1); // 已交班
        shift.setRemark(dto.getRemark());
        
        shiftMapper.updateById(shift);
    }

    @Override
    public ShiftVO getCurrentShift(Long warehouseId) {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<PosShift> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PosShift::getCashierId, userId)
               .eq(PosShift::getWarehouseId, warehouseId)
               .eq(PosShift::getStatus, 0);
        PosShift shift = shiftMapper.selectOne(wrapper);
        
        if (shift != null) {
            // 实时计算销售数据
            calculateShiftData(shift);
            return convertToVO(shift);
        }
        return null;
    }

    private String generateShiftNo() {
        String prefix = "BC" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        LambdaQueryWrapper<PosShift> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(PosShift::getShiftNo, prefix)
               .orderByDesc(PosShift::getShiftNo)
               .last("LIMIT 1");
        PosShift last = shiftMapper.selectOne(wrapper);
        
        int seq = 1;
        if (last != null) {
            String lastNo = last.getShiftNo();
            seq = Integer.parseInt(lastNo.substring(prefix.length())) + 1;
        }
        
        return prefix + String.format("%04d", seq);
    }

    private void calculateShiftData(PosShift shift) {
        // 查询班次期间的销售单
        LambdaQueryWrapper<PosSale> saleWrapper = new LambdaQueryWrapper<>();
        saleWrapper.eq(PosSale::getShiftId, shift.getId())
                   .eq(PosSale::getStatus, 1); // 已完成
        List<PosSale> sales = saleMapper.selectList(saleWrapper);
        
        BigDecimal saleAmount = BigDecimal.ZERO;
        int saleCount = 0;
        
        for (PosSale sale : sales) {
            saleAmount = saleAmount.add(sale.getReceivableAmount() != null ? sale.getReceivableAmount() : BigDecimal.ZERO);
            saleCount++;
        }
        
        // 查询现金支付金额
        BigDecimal cashAmount = BigDecimal.ZERO;
        if (!sales.isEmpty()) {
            List<Long> saleIds = sales.stream().map(PosSale::getId).collect(Collectors.toList());
            LambdaQueryWrapper<PosSalePayment> paymentWrapper = new LambdaQueryWrapper<>();
            paymentWrapper.in(PosSalePayment::getSaleId, saleIds)
                         .eq(PosSalePayment::getPaymentMethod, 1); // 现金
            List<PosSalePayment> payments = paymentMapper.selectList(paymentWrapper);
            
            for (PosSalePayment payment : payments) {
                cashAmount = cashAmount.add(payment.getAmount());
            }
        }
        
        shift.setSaleAmount(saleAmount);
        shift.setSaleCount(saleCount);
        shift.setCashAmount(cashAmount);
        shift.setReturnAmount(BigDecimal.ZERO); // TODO: 统计退货金额
        shift.setReturnCount(0);
    }

    private ShiftVO convertToVO(PosShift shift) {
        ShiftVO vo = new ShiftVO();
        BeanUtils.copyProperties(shift, vo);
        vo.setStatusName(shift.getStatus() == 0 ? "进行中" : "已交班");
        return vo;
    }
}
