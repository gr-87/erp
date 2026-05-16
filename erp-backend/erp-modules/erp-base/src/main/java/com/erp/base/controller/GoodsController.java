package com.erp.base.controller;

import com.erp.base.domain.dto.GoodsDTO;
import com.erp.base.domain.dto.GoodsQueryDTO;
import com.erp.base.domain.entity.BaseGoods;
import com.erp.base.domain.vo.GoodsDetailVO;
import com.erp.base.service.IGoodsService;
import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 商品管理控制器
 */
@Tag(name = "商品管理")
@RestController
@RequestMapping("/api/v1/base/goods")
public class GoodsController {

    private final IGoodsService goodsService;

    public GoodsController(IGoodsService goodsService) {
        this.goodsService = goodsService;
    }

    @Operation(summary = "分页查询商品列表")
    @PreAuthorize("hasAuthority('base:goods:list')")
    @GetMapping
    public R<PageResult<BaseGoods>> list(GoodsQueryDTO query) {
        return R.ok(goodsService.queryPage(query));
    }

    @Operation(summary = "获取所有商品(下拉选择用)")
    @GetMapping("/all")
    public R<List<GoodsDetailVO>> listAll() {
        return R.ok(goodsService.listAllEnabled());
    }

    @Operation(summary = "获取商品详情")
    @PreAuthorize("hasAuthority('base:goods:list')")
    @GetMapping("/{id}")
    public R<GoodsDetailVO> getById(@PathVariable Long id) {
        return R.ok(goodsService.getDetailById(id));
    }

    @Operation(summary = "根据条码查询商品")
    @GetMapping("/barcode/{barcode}")
    public R<GoodsDetailVO> getByBarcode(@PathVariable String barcode) {
        return R.ok(goodsService.getByBarcode(barcode));
    }

    @Operation(summary = "新增商品")
    @PreAuthorize("hasAuthority('base:goods:add')")
    @PostMapping
    public R<?> add(@Valid @RequestBody GoodsDTO dto) {
        goodsService.addGoods(dto);
        return R.ok();
    }

    @Operation(summary = "修改商品")
    @PreAuthorize("hasAuthority('base:goods:edit')")
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @Valid @RequestBody GoodsDTO dto) {
        goodsService.updateGoods(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除商品")
    @PreAuthorize("hasAuthority('base:goods:delete')")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        goodsService.deleteGoods(id);
        return R.ok();
    }

    @Operation(summary = "批量修改商品状态")
    @PreAuthorize("hasAuthority('base:goods:edit')")
    @PutMapping("/status/batch")
    @SuppressWarnings("unchecked")
    public R<?> batchUpdateStatus(@RequestBody Map<String, Object> params) {
        List<Long> ids = (List<Long>) params.get("ids");
        Integer status = (Integer) params.get("status");
        goodsService.batchUpdateStatus(ids, status);
        return R.ok();
    }
}
