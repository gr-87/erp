package com.erp.wms.controller;

import com.erp.common.result.R;
import com.erp.common.result.PageResult;
import com.erp.wms.domain.dto.StockFlowQueryDTO;
import com.erp.wms.domain.dto.StockQueryDTO;
import com.erp.purchase.domain.entity.WmsStock;
import com.erp.wms.domain.vo.StockFlowVO;
import com.erp.wms.domain.vo.StockVO;
import com.erp.wms.domain.vo.StockWarningVO;
import com.erp.wms.service.IWmsStockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 库存管理控制器
 */
@Tag(name = "库存管理")
@RestController
@RequestMapping("/api/v1/wms/stock")
public class StockController {

    private final IWmsStockService stockService;

    public StockController(IWmsStockService stockService) {
        this.stockService = stockService;
    }

    @Operation(summary = "分页查询库存列表")
    @PreAuthorize("hasAuthority('wms:stock:list')")
    @GetMapping
    public R<PageResult<StockVO>> list(StockQueryDTO query) {
        return R.ok(stockService.queryPage(query));
    }

    @Operation(summary = "获取商品库存详情")
    @GetMapping("/goods/{goodsId}")
    public R<List<WmsStock>> getByGoodsId(@PathVariable Long goodsId) {
        return R.ok(stockService.getByGoodsId(goodsId));
    }

    @Operation(summary = "获取库存预警列表")
    @PreAuthorize("hasAuthority('wms:stock:list')")
    @GetMapping("/warning")
    public R<List<StockWarningVO>> getWarningList() {
        return R.ok(stockService.getWarningList());
    }

    @Operation(summary = "查询库存流水")
    @PreAuthorize("hasAuthority('wms:stockflow:list')")
    @GetMapping("/flows")
    public R<PageResult<StockFlowVO>> queryFlows(StockFlowQueryDTO query) {
        return R.ok(stockService.queryFlows(query));
    }
}
