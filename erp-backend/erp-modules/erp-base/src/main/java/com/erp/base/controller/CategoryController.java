package com.erp.base.controller;

import com.erp.base.domain.dto.CategoryDTO;
import com.erp.base.domain.vo.CategoryTreeVO;
import com.erp.base.service.ICategoryService;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品分类控制器
 */
@Tag(name = "商品分类管理")
@RestController
@RequestMapping("/api/v1/base/categories")
public class CategoryController {

    private final ICategoryService categoryService;

    public CategoryController(ICategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Operation(summary = "获取分类列表")
    @GetMapping
    public R<List<CategoryTreeVO>> list() {
        return R.ok(categoryService.getCategoryTree());
    }

    @Operation(summary = "获取分类树")
    @GetMapping("/tree")
    public R<List<CategoryTreeVO>> getTree() {
        return R.ok(categoryService.getCategoryTree());
    }

    @Operation(summary = "新增分类")
    @PreAuthorize("hasAuthority('base:category:add')")
    @PostMapping
    public R<?> add(@Valid @RequestBody CategoryDTO dto) {
        categoryService.addCategory(dto);
        return R.ok();
    }

    @Operation(summary = "修改分类")
    @PreAuthorize("hasAuthority('base:category:edit')")
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @Valid @RequestBody CategoryDTO dto) {
        categoryService.updateCategory(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除分类")
    @PreAuthorize("hasAuthority('base:category:delete')")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return R.ok();
    }
}
