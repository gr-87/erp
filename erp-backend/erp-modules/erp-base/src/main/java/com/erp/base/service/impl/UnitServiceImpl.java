package com.erp.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.erp.base.domain.dto.UnitDTO;
import com.erp.base.domain.entity.BaseGoods;
import com.erp.base.domain.entity.BaseUnit;
import com.erp.base.domain.vo.UnitVO;
import com.erp.base.mapper.BaseGoodsMapper;
import com.erp.base.mapper.BaseUnitMapper;
import com.erp.base.service.IUnitService;
import com.erp.common.exception.BusinessException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 计量单位服务实现
 */
@Service
public class UnitServiceImpl implements IUnitService {

    private final BaseUnitMapper unitMapper;
    private final BaseGoodsMapper goodsMapper;

    public UnitServiceImpl(BaseUnitMapper unitMapper, BaseGoodsMapper goodsMapper) {
        this.unitMapper = unitMapper;
        this.goodsMapper = goodsMapper;
    }

    @Override
    public List<UnitVO> listAll() {
        LambdaQueryWrapper<BaseUnit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BaseUnit::getStatus, 1)
               .orderByAsc(BaseUnit::getId);
        
        List<BaseUnit> units = unitMapper.selectList(wrapper);
        
        return units.stream().map(unit -> {
            UnitVO vo = new UnitVO();
            BeanUtils.copyProperties(unit, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addUnit(UnitDTO dto) {
        // 校验单位名称唯一性
        LambdaQueryWrapper<BaseUnit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BaseUnit::getUnitName, dto.getUnitName());
        if (unitMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("单位名称已存在");
        }

        BaseUnit unit = new BaseUnit();
        BeanUtils.copyProperties(dto, unit);
        
        if (unit.getRate() == null) {
            unit.setRate(BigDecimal.ONE);
        }
        if (unit.getStatus() == null) {
            unit.setStatus(1);
        }

        unitMapper.insert(unit);
        return unit.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUnit(Long id, UnitDTO dto) {
        BaseUnit unit = unitMapper.selectById(id);
        if (unit == null) {
            throw new BusinessException("单位不存在");
        }

        // 校验单位名称唯一性
        LambdaQueryWrapper<BaseUnit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BaseUnit::getUnitName, dto.getUnitName())
               .ne(BaseUnit::getId, id);
        if (unitMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("单位名称已存在");
        }

        BeanUtils.copyProperties(dto, unit);
        unit.setId(id);
        unitMapper.updateById(unit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUnit(Long id) {
        BaseUnit unit = unitMapper.selectById(id);
        if (unit == null) {
            throw new BusinessException("单位不存在");
        }

        // 检查是否有商品使用该单位
        LambdaQueryWrapper<BaseGoods> goodsWrapper = new LambdaQueryWrapper<>();
        goodsWrapper.eq(BaseGoods::getUnitId, id);
        if (goodsMapper.selectCount(goodsWrapper) > 0) {
            throw new BusinessException("该单位已被商品使用，无法删除");
        }

        unitMapper.deleteById(id);
    }
}
