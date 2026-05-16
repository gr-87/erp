package com.erp.purchase.controller;

import com.erp.common.result.R;
import com.erp.common.result.PageResult;
import com.erp.purchase.domain.dto.PurOrderDTO;
import com.erp.purchase.domain.dto.PurOrderQueryDTO;
import com.erp.purchase.domain.vo.PurOrderDetailVO;
import com.erp.purchase.domain.vo.PurOrderVO;
import com.erp.purchase.service.IPurOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 采购订单控制器
 */
@Tag(name = "采购订单")
@RestController
@RequestMapping("/api/v1/purchase/orders")
public class PurOrderController {

    private final IPurOrderService orderService;

    public PurOrderController(IPurOrderService orderService) {
        this.orderService = orderService;
    }

    @Operation(summary = "分页查询采购订单列表")
    @PreAuthorize("hasAuthority('pur:order:list')")
    @GetMapping
    public R<PageResult<PurOrderVO>> list(PurOrderQueryDTO query) {
        return R.ok(orderService.queryPage(query));
    }

    @Operation(summary = "获取采购订单详情")
    @PreAuthorize("hasAuthority('pur:order:list')")
    @GetMapping("/{id}")
    public R<PurOrderDetailVO> getById(@PathVariable Long id) {
        return R.ok(orderService.getDetailById(id));
    }

    @Operation(summary = "获取待入库的采购订单")
    @GetMapping("/pending-receipt")
    public R<List<PurOrderVO>> getPendingReceipt() {
        return R.ok(orderService.getPendingReceiptOrders());
    }

    @Operation(summary = "新增采购订单")
    @PreAuthorize("hasAuthority('pur:order:add')")
    @PostMapping
    public R<Long> add(@Valid @RequestBody PurOrderDTO dto) {
        return R.ok(orderService.addOrder(dto));
    }

    @Operation(summary = "修改采购订单")
    @PreAuthorize("hasAuthority('pur:order:edit')")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody PurOrderDTO dto) {
        orderService.updateOrder(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除采购订单")
    @PreAuthorize("hasAuthority('pur:order:delete')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return R.ok();
    }

    @Operation(summary = "提交采购订单")
    @PreAuthorize("hasAuthority('pur:order:edit')")
    @PutMapping("/{id}/submit")
    public R<Void> submit(@PathVariable Long id) {
        orderService.submitOrder(id);
        return R.ok();
    }

    @Operation(summary = "审核采购订单")
    @PreAuthorize("hasAuthority('pur:order:audit')")
    @PutMapping("/{id}/audit")
    public R<Void> audit(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Boolean approved = (Boolean) params.get("approved");
        String auditRemark = (String) params.get("auditRemark");
        orderService.auditOrder(id, approved, auditRemark);
        return R.ok();
    }

    @Operation(summary = "关闭采购订单")
    @PreAuthorize("hasAuthority('pur:order:edit')")
    @PutMapping("/{id}/close")
    public R<Void> close(@PathVariable Long id) {
        orderService.closeOrder(id);
        return R.ok();
    }
}
