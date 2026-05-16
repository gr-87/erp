package com.erp.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.erp.base.domain.dto.WarehouseDTO;
import com.erp.base.domain.entity.BaseWarehouse;
import com.erp.base.mapper.BaseWarehouseMapper;
import com.erp.base.service.IWarehouseService;
import com.erp.common.exception.BusinessException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 仓库服务实现
 */
@Service
public class WarehouseServiceImpl implements IWarehouseService {

    private final BaseWarehouseMapper warehouseMapper;

    public WarehouseServiceImpl(BaseWarehouseMapper warehouseMapper) {
        this.warehouseMapper = warehouseMapper;
    }

    @Override
    public List<BaseWarehouse> list(String warehouseName, Integer warehouseType, Integer status) {
        LambdaQueryWrapper<BaseWarehouse> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(warehouseName), BaseWarehouse::getWarehouseName, warehouseName)
               .eq(warehouseType != null, BaseWarehouse::getWarehouseType, warehouseType)
               .eq(status != null, BaseWarehouse::getStatus, status)
               .orderByAsc(BaseWarehouse::getSort)
               .orderByAsc(BaseWarehouse::getId);
        return warehouseMapper.selectList(wrapper);
    }

    @Override
    public List<BaseWarehouse> listAllEnabled() {
        LambdaQueryWrapper<BaseWarehouse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BaseWarehouse::getStatus, 1)
               .orderByAsc(BaseWarehouse::getSort)
               .orderByAsc(BaseWarehouse::getId);
        return warehouseMapper.selectList(wrapper);
    }

    @Override
    public BaseWarehouse getById(Long id) {
        return warehouseMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addWarehouse(WarehouseDTO dto) {
        // 生成或校验仓库编码
        String warehouseCode = dto.getWarehouseCode();
        if (!StringUtils.hasText(warehouseCode)) {
            warehouseCode = generateWarehouseCode();
        } else {
            // 校验编码唯一性
            LambdaQueryWrapper<BaseWarehouse> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BaseWarehouse::getWarehouseCode, warehouseCode);
            if (warehouseMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("仓库编码已存在");
            }
        }

        BaseWarehouse warehouse = new BaseWarehouse();
        BeanUtils.copyProperties(dto, warehouse);
        warehouse.setWarehouseCode(warehouseCode);

        // 设置默认值
        if (warehouse.getWarehouseType() == null) {
            warehouse.setWarehouseType(1);
        }
        if (warehouse.getSort() == null) {
            warehouse.setSort(0);
        }
        if (warehouse.getStatus() == null) {
            warehouse.setStatus(1);
        }

        warehouseMapper.insert(warehouse);
        return warehouse.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWarehouse(Long id, WarehouseDTO dto) {
        BaseWarehouse warehouse = warehouseMapper.selectById(id);
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }

        // 校验编码唯一性
        if (StringUtils.hasText(dto.getWarehouseCode()) && !dto.getWarehouseCode().equals(warehouse.getWarehouseCode())) {
            LambdaQueryWrapper<BaseWarehouse> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BaseWarehouse::getWarehouseCode, dto.getWarehouseCode())
                   .ne(BaseWarehouse::getId, id);
            if (warehouseMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("仓库编码已存在");
            }
        }

        BeanUtils.copyProperties(dto, warehouse);
        warehouse.setId(id);
        warehouseMapper.updateById(warehouse);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteWarehouse(Long id) {
        BaseWarehouse warehouse = warehouseMapper.selectById(id);
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }

        // TODO: 检查是否有库存

        warehouseMapper.deleteById(id);
    }

    /**
     * 生成仓库编码
     */
    private String generateWarehouseCode() {
        String prefix = "WH";
        LambdaQueryWrapper<BaseWarehouse> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(BaseWarehouse::getWarehouseCode, prefix)
               .orderByDesc(BaseWarehouse::getWarehouseCode)
               .last("LIMIT 1");
        BaseWarehouse lastWarehouse = warehouseMapper.selectOne(wrapper);

        int seq = 1;
        if (lastWarehouse != null) {
            String lastCode = lastWarehouse.getWarehouseCode();
            seq = Integer.parseInt(lastCode.substring(prefix.length())) + 1;
        }

        return prefix + String.format("%03d", seq);
    }
}
