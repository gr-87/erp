package com.erp.purchase.controller;

import com.erp.common.result.R;
import com.erp.common.result.PageResult;
import com.erp.purchase.domain.dto.PurRequestDTO;
import com.erp.purchase.domain.dto.PurRequestQueryDTO;
import com.erp.purchase.domain.vo.PurRequestDetailVO;
import com.erp.purchase.domain.vo.PurRequestVO;
import com.erp.purchase.service.IPurRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 采购申请控制器
 */
@Tag(name = "采购申请")
@RestController
@RequestMapping("/api/v1/purchase/requests")
public class PurRequestController {

    private final IPurRequestService requestService;

    public PurRequestController(IPurRequestService requestService) {
        this.requestService = requestService;
    }

    @Operation(summary = "分页查询采购申请列表")
    @PreAuthorize("hasAuthority('pur:request:list')")
    @GetMapping
    public R<PageResult<PurRequestVO>> list(PurRequestQueryDTO query) {
        return R.ok(requestService.queryPage(query));
    }

    @Operation(summary = "获取采购申请详情")
    @PreAuthorize("hasAuthority('pur:request:list')")
    @GetMapping("/{id}")
    public R<PurRequestDetailVO> getById(@PathVariable Long id) {
        return R.ok(requestService.getDetailById(id));
    }

    @Operation(summary = "新增采购申请")
    @PreAuthorize("hasAuthority('pur:request:add')")
    @PostMapping
    public R<Long> add(@Valid @RequestBody PurRequestDTO dto) {
        return R.ok(requestService.addRequest(dto));
    }

    @Operation(summary = "修改采购申请")
    @PreAuthorize("hasAuthority('pur:request:edit')")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody PurRequestDTO dto) {
        requestService.updateRequest(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除采购申请")
    @PreAuthorize("hasAuthority('pur:request:delete')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        requestService.deleteRequest(id);
        return R.ok();
    }

    @Operation(summary = "提交采购申请")
    @PreAuthorize("hasAuthority('pur:request:edit')")
    @PutMapping("/{id}/submit")
    public R<Void> submit(@PathVariable Long id) {
        requestService.submitRequest(id);
        return R.ok();
    }

    @Operation(summary = "审核采购申请")
    @PreAuthorize("hasAuthority('pur:request:audit')")
    @PutMapping("/{id}/audit")
    public R<Void> audit(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Boolean approved = (Boolean) params.get("approved");
        String auditRemark = (String) params.get("auditRemark");
        requestService.auditRequest(id, approved, auditRemark);
        return R.ok();
    }

    @Operation(summary = "采购申请转订单")
    @PreAuthorize("hasAuthority('pur:order:add')")
    @PostMapping("/{id}/to-order")
    public R<Long> toOrder(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Long supplierId = Long.valueOf(params.get("supplierId").toString());
        Long warehouseId = Long.valueOf(params.get("warehouseId").toString());
        String expectDate = params.get("expectDate") != null ? params.get("expectDate").toString() : null;
        return R.ok(requestService.convertToOrder(id, supplierId, warehouseId, expectDate));
    }
}
