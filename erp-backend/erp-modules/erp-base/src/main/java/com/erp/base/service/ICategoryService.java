package com.erp.base.service;

import com.erp.base.domain.dto.CategoryDTO;
import com.erp.base.domain.vo.CategoryTreeVO;

import java.util.List;

/**
 * 商品分类服务接口
 */
public interface ICategoryService {

    /**
     * 获取分类树
     */
    List<CategoryTreeVO> getCategoryTree();

    /**
     * 新增分类
     */
    Long addCategory(CategoryDTO dto);

    /**
     * 修改分类
     */
    void updateCategory(Long id, CategoryDTO dto);

    /**
     * 删除分类
     */
    void deleteCategory(Long id);
}
