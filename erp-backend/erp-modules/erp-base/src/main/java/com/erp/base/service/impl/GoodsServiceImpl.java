package com.erp.base.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.base.domain.dto.GoodsDTO;
import com.erp.base.domain.dto.GoodsQueryDTO;
import com.erp.base.domain.entity.BaseCategory;
import com.erp.base.domain.entity.BaseGoods;
import com.erp.base.domain.entity.BaseGoodsBarcode;
import com.erp.base.domain.entity.BaseUnit;
import com.erp.base.domain.vo.GoodsDetailVO;
import com.erp.base.mapper.BaseCategoryMapper;
import com.erp.base.mapper.BaseGoodsBarcodeMapper;
import com.erp.base.mapper.BaseGoodsMapper;
import com.erp.base.mapper.BaseUnitMapper;
import com.erp.base.service.IGoodsService;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品服务实现
 */
@Service
public class GoodsServiceImpl implements IGoodsService {

    private final BaseGoodsMapper goodsMapper;
    private final BaseGoodsBarcodeMapper barcodeMapper;
    private final BaseCategoryMapper categoryMapper;
    private final BaseUnitMapper unitMapper;

    public GoodsServiceImpl(BaseGoodsMapper goodsMapper, 
                           BaseGoodsBarcodeMapper barcodeMapper,
                           BaseCategoryMapper categoryMapper,
                           BaseUnitMapper unitMapper) {
        this.goodsMapper = goodsMapper;
        this.barcodeMapper = barcodeMapper;
        this.categoryMapper = categoryMapper;
        this.unitMapper = unitMapper;
    }

    @Override
    public PageResult<BaseGoods> queryPage(GoodsQueryDTO query) {
        Page<BaseGoods> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<BaseGoods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getCategoryId() != null, BaseGoods::getCategoryId, query.getCategoryId())
               .like(StringUtils.hasText(query.getGoodsCode()), BaseGoods::getGoodsCode, query.getGoodsCode())
               .like(StringUtils.hasText(query.getGoodsName()), BaseGoods::getGoodsName, query.getGoodsName())
               .eq(query.getStatus() != null, BaseGoods::getStatus, query.getStatus())
               .orderByDesc(BaseGoods::getCreateTime);

        Page<BaseGoods> result = goodsMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), 
                            query.getPageNum(), query.getPageSize());
    }

    @Override
    public List<GoodsDetailVO> listAllEnabled() {
        LambdaQueryWrapper<BaseGoods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BaseGoods::getStatus, 1)
               .orderByAsc(BaseGoods::getGoodsCode);
        List<BaseGoods> goodsList = goodsMapper.selectList(wrapper);
        return goodsList.stream().map(this::buildDetailVO).collect(Collectors.toList());
    }

    @Override
    public GoodsDetailVO getDetailById(Long id) {
        BaseGoods goods = goodsMapper.selectById(id);
        if (goods == null) {
            throw new BusinessException("商品不存在");
        }
        return buildDetailVO(goods);
    }

    @Override
    public GoodsDetailVO getByBarcode(String barcode) {
        LambdaQueryWrapper<BaseGoodsBarcode> barcodeWrapper = new LambdaQueryWrapper<>();
        barcodeWrapper.eq(BaseGoodsBarcode::getBarcode, barcode);
        BaseGoodsBarcode goodsBarcode = barcodeMapper.selectOne(barcodeWrapper);
        
        if (goodsBarcode == null) {
            throw new BusinessException("条码不存在");
        }
        
        return getDetailById(goodsBarcode.getGoodsId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addGoods(GoodsDTO dto) {
        // 生成或校验商品编码
        String goodsCode = dto.getGoodsCode();
        if (!StringUtils.hasText(goodsCode)) {
            goodsCode = generateGoodsCode();
        } else {
            // 校验编码唯一性
            LambdaQueryWrapper<BaseGoods> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BaseGoods::getGoodsCode, goodsCode);
            if (goodsMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("商品编码已存在");
            }
        }

        // 校验条码唯一性
        if (!CollectionUtils.isEmpty(dto.getBarcodes())) {
            for (String barcode : dto.getBarcodes()) {
                LambdaQueryWrapper<BaseGoodsBarcode> barcodeWrapper = new LambdaQueryWrapper<>();
                barcodeWrapper.eq(BaseGoodsBarcode::getBarcode, barcode);
                if (barcodeMapper.selectCount(barcodeWrapper) > 0) {
                    throw new BusinessException("条码 " + barcode + " 已存在");
                }
            }
        }

        BaseGoods goods = new BaseGoods();
        BeanUtils.copyProperties(dto, goods);
        goods.setGoodsCode(goodsCode);
        
        // 处理图片列表
        if (!CollectionUtils.isEmpty(dto.getImages())) {
            goods.setImages(JSON.toJSONString(dto.getImages()));
        }
        
        if (goods.getStatus() == null) {
            goods.setStatus(1);
        }

        goodsMapper.insert(goods);

        // 保存条码
        saveBarcodes(goods.getId(), dto.getBarcodes());

        return goods.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGoods(Long id, GoodsDTO dto) {
        BaseGoods goods = goodsMapper.selectById(id);
        if (goods == null) {
            throw new BusinessException("商品不存在");
        }

        // 校验编码唯一性
        if (StringUtils.hasText(dto.getGoodsCode()) && !dto.getGoodsCode().equals(goods.getGoodsCode())) {
            LambdaQueryWrapper<BaseGoods> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BaseGoods::getGoodsCode, dto.getGoodsCode())
                   .ne(BaseGoods::getId, id);
            if (goodsMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("商品编码已存在");
            }
        }

        BeanUtils.copyProperties(dto, goods);
        goods.setId(id);
        
        // 处理图片列表
        if (!CollectionUtils.isEmpty(dto.getImages())) {
            goods.setImages(JSON.toJSONString(dto.getImages()));
        }

        goodsMapper.updateById(goods);

        // 更新条码：先删除旧的，再添加新的
        LambdaQueryWrapper<BaseGoodsBarcode> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(BaseGoodsBarcode::getGoodsId, id);
        barcodeMapper.delete(deleteWrapper);
        
        saveBarcodes(id, dto.getBarcodes());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGoods(Long id) {
        BaseGoods goods = goodsMapper.selectById(id);
        if (goods == null) {
            throw new BusinessException("商品不存在");
        }

        // TODO: 检查是否有库存
        // TODO: 检查是否有未完成的单据

        // 删除条码
        LambdaQueryWrapper<BaseGoodsBarcode> barcodeWrapper = new LambdaQueryWrapper<>();
        barcodeWrapper.eq(BaseGoodsBarcode::getGoodsId, id);
        barcodeMapper.delete(barcodeWrapper);

        // 删除商品
        goodsMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        if (CollectionUtils.isEmpty(ids)) {
            throw new BusinessException("请选择要操作的商品");
        }
        if (status == null || (status != 0 && status != 1 && status != 2)) {
            throw new BusinessException("状态值无效");
        }

        LambdaUpdateWrapper<BaseGoods> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(BaseGoods::getId, ids)
               .set(BaseGoods::getStatus, status);
        goodsMapper.update(null, wrapper);
    }

    /**
     * 生成商品编码
     */
    private String generateGoodsCode() {
        // 格式: SP + 年月日 + 4位序号
        String prefix = "SP" + java.time.LocalDate.now().format(
                java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        LambdaQueryWrapper<BaseGoods> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(BaseGoods::getGoodsCode, prefix)
               .orderByDesc(BaseGoods::getGoodsCode)
               .last("LIMIT 1");
        BaseGoods lastGoods = goodsMapper.selectOne(wrapper);
        
        int seq = 1;
        if (lastGoods != null) {
            String lastCode = lastGoods.getGoodsCode();
            seq = Integer.parseInt(lastCode.substring(prefix.length())) + 1;
        }
        
        return prefix + String.format("%04d", seq);
    }

    /**
     * 保存条码
     */
    private void saveBarcodes(Long goodsId, List<String> barcodes) {
        if (CollectionUtils.isEmpty(barcodes)) {
            return;
        }
        
        boolean isFirst = true;
        for (String barcode : barcodes) {
            if (!StringUtils.hasText(barcode)) {
                continue;
            }
            BaseGoodsBarcode goodsBarcode = new BaseGoodsBarcode();
            goodsBarcode.setGoodsId(goodsId);
            goodsBarcode.setBarcode(barcode);
            goodsBarcode.setIsDefault(isFirst ? 1 : 0);
            barcodeMapper.insert(goodsBarcode);
            isFirst = false;
        }
    }

    /**
     * 构建商品详情VO
     */
    private GoodsDetailVO buildDetailVO(BaseGoods goods) {
        GoodsDetailVO vo = new GoodsDetailVO();
        BeanUtils.copyProperties(goods, vo);

        // 获取分类名称
        if (goods.getCategoryId() != null) {
            BaseCategory category = categoryMapper.selectById(goods.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getCategoryName());
            }
        }

        // 获取单位名称
        if (goods.getUnitId() != null) {
            BaseUnit unit = unitMapper.selectById(goods.getUnitId());
            if (unit != null) {
                vo.setUnitName(unit.getUnitName());
            }
        }

        // 解析图片列表
        if (StringUtils.hasText(goods.getImages())) {
            vo.setImages(JSON.parseArray(goods.getImages(), String.class));
        } else {
            vo.setImages(new ArrayList<>());
        }

        // 获取条码列表
        LambdaQueryWrapper<BaseGoodsBarcode> barcodeWrapper = new LambdaQueryWrapper<>();
        barcodeWrapper.eq(BaseGoodsBarcode::getGoodsId, goods.getId());
        List<BaseGoodsBarcode> barcodes = barcodeMapper.selectList(barcodeWrapper);
        
        vo.setBarcodes(barcodes.stream().map(b -> {
            GoodsDetailVO.BarcodeVO barcodeVO = new GoodsDetailVO.BarcodeVO();
            barcodeVO.setId(b.getId());
            barcodeVO.setBarcode(b.getBarcode());
            barcodeVO.setIsDefault(b.getIsDefault());
            return barcodeVO;
        }).collect(Collectors.toList()));

        return vo;
    }
}
