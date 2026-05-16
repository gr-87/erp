package com.erp.sale.controller;

import com.erp.common.result.R;
import com.erp.common.result.PageResult;
import com.erp.sale.domain.dto.SaleDeliveryDTO;
import com.erp.sale.domain.dto.SaleDeliveryQueryDTO;
import com.erp.sale.domain.vo.SaleDeliveryDetailVO;
import com.erp.sale.service.ISaleDeliveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 销售发货控制器
 */
@Tag(name = "销售发货")
@RestController
@RequestMapping("/api/v1/sale/deliveries")
public class SaleDeliveryController {

    private final ISaleDeliveryService deliveryService;

    public SaleDeliveryController(ISaleDeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @Operation(summary = "分页查询发货单列表")
    @PreAuthorize("hasAuthority('sale:delivery:list')")
    @GetMapping
    public R<PageResult<?>> list(SaleDeliveryQueryDTO query) {
        return R.ok(deliveryService.queryPage(query));
    }

    @Operation(summary = "获取发货单详情")
    @PreAuthorize("hasAuthority('sale:delivery:list')")
    @GetMapping("/{id}")
    public R<SaleDeliveryDetailVO> getById(@PathVariable Long id) {
        return R.ok(deliveryService.getDetailById(id));
    }

    @Operation(summary = "新增发货单")
    @PreAuthorize("hasAuthority('sale:delivery:add')")
    @PostMapping
    public R<?> add(@Valid @RequestBody SaleDeliveryDTO dto) {
        deliveryService.addDelivery(dto);
        return R.ok();
    }

    @Operation(summary = "确认发货")
    @PreAuthorize("hasAuthority('sale:delivery:confirm')")
    @PutMapping("/{id}/confirm")
    public R<?> confirm(@PathVariable Long id) {
        deliveryService.confirmDelivery(id);
        return R.ok();
    }

    @Operation(summary = "删除发货单")
    @PreAuthorize("hasAuthority('sale:delivery:delete')")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        deliveryService.deleteDelivery(id);
        return R.ok();
    }
}
