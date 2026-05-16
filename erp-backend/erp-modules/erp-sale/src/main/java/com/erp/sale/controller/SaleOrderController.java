package com.erp.sale.controller;

import com.erp.common.result.R;
import com.erp.common.result.PageResult;
import com.erp.sale.domain.dto.SaleOrderDTO;
import com.erp.sale.domain.dto.SaleOrderQueryDTO;
import com.erp.sale.domain.vo.SaleOrderDetailVO;
import com.erp.sale.service.ISaleOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 销售订单控制器
 */
@Tag(name = "销售订单")
@RestController
@RequestMapping("/api/v1/sale/orders")
public class SaleOrderController {

    private final ISaleOrderService orderService;

    public SaleOrderController(ISaleOrderService orderService) {
        this.orderService = orderService;
    }

    @Operation(summary = "分页查询销售订单列表")
    @PreAuthorize("hasAuthority('sale:order:list')")
    @GetMapping
    public R<PageResult<?>> list(SaleOrderQueryDTO query) {
        return R.ok(orderService.queryPage(query));
    }

    @Operation(summary = "获取销售订单详情")
    @PreAuthorize("hasAuthority('sale:order:list')")
    @GetMapping("/{id}")
    public R<SaleOrderDetailVO> getById(@PathVariable Long id) {
        return R.ok(orderService.getDetailById(id));
    }

    @Operation(summary = "获取待发货的销售订单")
    @GetMapping("/pending-delivery")
    public R<List<?>> getPendingDelivery() {
        return R.ok(orderService.getPendingDeliveryOrders());
    }

    @Operation(summary = "新增销售订单")
    @PreAuthorize("hasAuthority('sale:order:add')")
    @PostMapping
    public R<?> add(@Valid @RequestBody SaleOrderDTO dto) {
        orderService.addOrder(dto);
        return R.ok();
    }

    @Operation(summary = "修改销售订单")
    @PreAuthorize("hasAuthority('sale:order:edit')")
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @Valid @RequestBody SaleOrderDTO dto) {
        orderService.updateOrder(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除销售订单")
    @PreAuthorize("hasAuthority('sale:order:delete')")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return R.ok();
    }

    @Operation(summary = "提交销售订单")
    @PreAuthorize("hasAuthority('sale:order:edit')")
    @PutMapping("/{id}/submit")
    public R<?> submit(@PathVariable Long id) {
        orderService.submitOrder(id);
        return R.ok();
    }

    @Operation(summary = "审核销售订单")
    @PreAuthorize("hasAuthority('sale:order:audit')")
    @PutMapping("/{id}/audit")
    public R<?> audit(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Boolean approved = (Boolean) params.get("approved");
        String auditRemark = (String) params.get("auditRemark");
        orderService.auditOrder(id, approved, auditRemark);
        return R.ok();
    }

    @Operation(summary = "关闭销售订单")
    @PreAuthorize("hasAuthority('sale:order:edit')")
    @PutMapping("/{id}/close")
    public R<?> close(@PathVariable Long id) {
        orderService.closeOrder(id);
        return R.ok();
    }
}
