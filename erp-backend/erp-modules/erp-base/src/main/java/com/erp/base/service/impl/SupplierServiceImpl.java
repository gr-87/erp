package com.erp.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.base.domain.dto.SupplierDTO;
import com.erp.base.domain.dto.SupplierQueryDTO;
import com.erp.base.domain.entity.BaseSupplier;
import com.erp.base.mapper.BaseSupplierMapper;
import com.erp.base.service.ISupplierService;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 供应商服务实现
 */
@Service
public class SupplierServiceImpl implements ISupplierService {

    private final BaseSupplierMapper supplierMapper;

    public SupplierServiceImpl(BaseSupplierMapper supplierMapper) {
        this.supplierMapper = supplierMapper;
    }

    @Override
    public PageResult<BaseSupplier> queryPage(SupplierQueryDTO query) {
        Page<BaseSupplier> page = new Page<>(query.getPageNum(), query.getPageSize());

        LambdaQueryWrapper<BaseSupplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getSupplierCode()), BaseSupplier::getSupplierCode, query.getSupplierCode())
               .like(StringUtils.hasText(query.getSupplierName()), BaseSupplier::getSupplierName, query.getSupplierName())
               .eq(query.getLevel() != null, BaseSupplier::getLevel, query.getLevel())
               .eq(query.getStatus() != null, BaseSupplier::getStatus, query.getStatus())
               .orderByDesc(BaseSupplier::getCreateTime);

        Page<BaseSupplier> result = supplierMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(),
                query.getPageNum(), query.getPageSize());
    }

    @Override
    public List<BaseSupplier> listAllEnabled() {
        LambdaQueryWrapper<BaseSupplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BaseSupplier::getStatus, 1)
               .orderByAsc(BaseSupplier::getSupplierCode);
        return supplierMapper.selectList(wrapper);
    }

    @Override
    public BaseSupplier getById(Long id) {
        return supplierMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addSupplier(SupplierDTO dto) {
        // 生成或校验供应商编码
        String supplierCode = dto.getSupplierCode();
        if (!StringUtils.hasText(supplierCode)) {
            supplierCode = generateSupplierCode();
        } else {
            // 校验编码唯一性
            LambdaQueryWrapper<BaseSupplier> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BaseSupplier::getSupplierCode, supplierCode);
            if (supplierMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("供应商编码已存在");
            }
        }

        BaseSupplier supplier = new BaseSupplier();
        BeanUtils.copyProperties(dto, supplier);
        supplier.setSupplierCode(supplierCode);

        // 设置默认值
        if (supplier.getCreditLimit() == null) {
            supplier.setCreditLimit(BigDecimal.ZERO);
        }
        if (supplier.getPaymentDays() == null) {
            supplier.setPaymentDays(0);
        }
        if (supplier.getLevel() == null) {
            supplier.setLevel(1);
        }
        if (supplier.getStatus() == null) {
            supplier.setStatus(1);
        }

        supplierMapper.insert(supplier);
        return supplier.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSupplier(Long id, SupplierDTO dto) {
        BaseSupplier supplier = supplierMapper.selectById(id);
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }

        // 校验编码唯一性
        if (StringUtils.hasText(dto.getSupplierCode()) && !dto.getSupplierCode().equals(supplier.getSupplierCode())) {
            LambdaQueryWrapper<BaseSupplier> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BaseSupplier::getSupplierCode, dto.getSupplierCode())
                   .ne(BaseSupplier::getId, id);
            if (supplierMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("供应商编码已存在");
            }
        }

        BeanUtils.copyProperties(dto, supplier);
        supplier.setId(id);
        supplierMapper.updateById(supplier);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSupplier(Long id) {
        BaseSupplier supplier = supplierMapper.selectById(id);
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }

        // TODO: 检查是否有未完成的采购单据

        supplierMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        BaseSupplier supplier = supplierMapper.selectById(id);
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }

        if (status == null || (status != 0 && status != 1 && status != 2)) {
            throw new BusinessException("状态值无效");
        }

        supplier.setStatus(status);
        supplierMapper.updateById(supplier);
    }

    /**
     * 生成供应商编码
     */
    private String generateSupplierCode() {
        String prefix = "GYS";
        LambdaQueryWrapper<BaseSupplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(BaseSupplier::getSupplierCode, prefix)
               .orderByDesc(BaseSupplier::getSupplierCode)
               .last("LIMIT 1");
        BaseSupplier lastSupplier = supplierMapper.selectOne(wrapper);

        int seq = 1;
        if (lastSupplier != null) {
            String lastCode = lastSupplier.getSupplierCode();
            seq = Integer.parseInt(lastCode.substring(prefix.length())) + 1;
        }

        return prefix + String.format("%03d", seq);
    }
}
