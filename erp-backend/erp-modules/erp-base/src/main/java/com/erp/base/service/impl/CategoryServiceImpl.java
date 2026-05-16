package com.erp.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.erp.base.domain.dto.CategoryDTO;
import com.erp.base.domain.entity.BaseCategory;
import com.erp.base.domain.entity.BaseGoods;
import com.erp.base.domain.vo.CategoryTreeVO;
import com.erp.base.mapper.BaseCategoryMapper;
import com.erp.base.mapper.BaseGoodsMapper;
import com.erp.base.service.ICategoryService;
import com.erp.common.exception.BusinessException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品分类服务实现
 */
@Service
public class CategoryServiceImpl implements ICategoryService {

    private final BaseCategoryMapper categoryMapper;
    private final BaseGoodsMapper goodsMapper;

    public CategoryServiceImpl(BaseCategoryMapper categoryMapper, BaseGoodsMapper goodsMapper) {
        this.categoryMapper = categoryMapper;
        this.goodsMapper = goodsMapper;
    }

    @Override
    public List<CategoryTreeVO> getCategoryTree() {
        LambdaQueryWrapper<BaseCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(BaseCategory::getSort);
        List<BaseCategory> categories = categoryMapper.selectList(wrapper);
        return buildTree(categories);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addCategory(CategoryDTO dto) {
        // 校验分类编码唯一性
        if (StringUtils.hasText(dto.getCategoryCode())) {
            LambdaQueryWrapper<BaseCategory> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BaseCategory::getCategoryCode, dto.getCategoryCode());
            if (categoryMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("分类编码已存在");
            }
        }

        BaseCategory category = new BaseCategory();
        BeanUtils.copyProperties(dto, category);

        // 计算层级
        Long parentId = dto.getParentId();
        if (parentId == null || parentId == 0) {
            category.setParentId(0L);
            category.setLevel(1);
        } else {
            BaseCategory parent = categoryMapper.selectById(parentId);
            if (parent == null) {
                throw new BusinessException("父分类不存在");
            }
            if (parent.getLevel() >= 3) {
                throw new BusinessException("分类最多支持3级");
            }
            category.setLevel(parent.getLevel() + 1);
        }

        // 自动计算排序
        if (dto.getSort() == null || dto.getSort() == 0) {
            Integer maxSort = getMaxSortByParentId(category.getParentId());
            category.setSort(maxSort + 1);
        }

        if (category.getStatus() == null) {
            category.setStatus(1);
        }

        categoryMapper.insert(category);
        return category.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCategory(Long id, CategoryDTO dto) {
        BaseCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }

        // 校验分类编码唯一性
        if (StringUtils.hasText(dto.getCategoryCode())) {
            LambdaQueryWrapper<BaseCategory> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BaseCategory::getCategoryCode, dto.getCategoryCode())
                   .ne(BaseCategory::getId, id);
            if (categoryMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("分类编码已存在");
            }
        }

        BeanUtils.copyProperties(dto, category);
        category.setId(id);
        categoryMapper.updateById(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long id) {
        BaseCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }

        // 检查是否有子分类
        LambdaQueryWrapper<BaseCategory> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(BaseCategory::getParentId, id);
        if (categoryMapper.selectCount(childWrapper) > 0) {
            throw new BusinessException("存在子分类，无法删除");
        }

        // 检查是否有商品归属
        LambdaQueryWrapper<BaseGoods> goodsWrapper = new LambdaQueryWrapper<>();
        goodsWrapper.eq(BaseGoods::getCategoryId, id);
        if (goodsMapper.selectCount(goodsWrapper) > 0) {
            throw new BusinessException("该分类下存在商品，无法删除");
        }

        categoryMapper.deleteById(id);
    }

    /**
     * 获取同级分类的最大排序值
     */
    private Integer getMaxSortByParentId(Long parentId) {
        LambdaQueryWrapper<BaseCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BaseCategory::getParentId, parentId != null ? parentId : 0)
               .orderByDesc(BaseCategory::getSort)
               .last("LIMIT 1");
        BaseCategory category = categoryMapper.selectOne(wrapper);
        return category != null ? category.getSort() : 0;
    }

    /**
     * 构建分类树
     */
    private List<CategoryTreeVO> buildTree(List<BaseCategory> categories) {
        List<CategoryTreeVO> voList = categories.stream().map(c -> {
            CategoryTreeVO vo = new CategoryTreeVO();
            BeanUtils.copyProperties(c, vo);
            return vo;
        }).collect(Collectors.toList());

        Map<Long, List<CategoryTreeVO>> parentMap = voList.stream()
                .collect(Collectors.groupingBy(CategoryTreeVO::getParentId));

        voList.forEach(vo -> vo.setChildren(parentMap.get(vo.getId())));

        return voList.stream()
                .filter(vo -> vo.getParentId() == null || vo.getParentId() == 0)
                .collect(Collectors.toList());
    }
}
