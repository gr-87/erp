package com.erp.wms.controller;

import com.erp.common.result.R;
import com.erp.common.result.PageResult;
import com.erp.wms.domain.dto.TransferDTO;
import com.erp.wms.domain.dto.TransferQueryDTO;
import com.erp.wms.domain.vo.TransferDetailVO;
import com.erp.wms.domain.vo.TransferVO;
import com.erp.wms.service.ITransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 调拨管理控制器
 */
@Tag(name = "调拨管理")
@RestController
@RequestMapping({"/api/v1/wms/transfers", "/api/v1/warehouse/transfers"})
public class TransferController {

    private final ITransferService transferService;

    public TransferController(ITransferService transferService) {
        this.transferService = transferService;
    }

    @Operation(summary = "分页查询调拨单列表")
    @PreAuthorize("hasAuthority('wms:transfer:list')")
    @GetMapping
    public R<PageResult<TransferVO>> list(TransferQueryDTO query) {
        return R.ok(transferService.queryPage(query));
    }

    @Operation(summary = "获取调拨单详情")
    @PreAuthorize("hasAuthority('wms:transfer:list')")
    @GetMapping("/{id}")
    public R<TransferDetailVO> getById(@PathVariable Long id) {
        return R.ok(transferService.getDetailById(id));
    }

    @Operation(summary = "新增调拨单")
    @PreAuthorize("hasAuthority('wms:transfer:add')")
    @PostMapping
    public R<Long> add(@Valid @RequestBody TransferDTO dto) {
        return R.ok(transferService.addTransfer(dto));
    }

    @Operation(summary = "编辑调拨单")
    @PreAuthorize("hasAuthority('wms:transfer:edit')")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody TransferDTO dto) {
        dto.setId(id);
        transferService.updateTransfer(dto);
        return R.ok();
    }

    @Operation(summary = "删除调拨单")
    @PreAuthorize("hasAuthority('wms:transfer:delete')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        transferService.deleteTransfer(id);
        return R.ok();
    }

    @Operation(summary = "提交审核")
    @PreAuthorize("hasAuthority('wms:transfer:edit')")
    @PutMapping("/{id}/submit")
    public R<Void> submitAudit(@PathVariable Long id) {
        transferService.submitAudit(id);
        return R.ok();
    }

    @Operation(summary = "审核调拨单")
    @PreAuthorize("hasAuthority('wms:transfer:audit')")
    @PutMapping("/{id}/audit")
    public R<Void> audit(@PathVariable Long id,
                         @RequestParam Boolean passed,
                         @RequestParam(required = false) String remark) {
        transferService.auditTransfer(id, passed, remark);
        return R.ok();
    }

    @Operation(summary = "调出确认")
    @PreAuthorize("hasAuthority('wms:transfer:out')")
    @PutMapping("/{id}/out")
    public R<Void> confirmOut(@PathVariable Long id) {
        transferService.confirmOut(id);
        return R.ok();
    }

    @Operation(summary = "调入确认")
    @PreAuthorize("hasAuthority('wms:transfer:in')")
    @PutMapping("/{id}/in")
    public R<Void> confirmIn(@PathVariable Long id) {
        transferService.confirmIn(id);
        return R.ok();
    }

    @Operation(summary = "取消调拨单")
    @PreAuthorize("hasAuthority('wms:transfer:edit')")
    @PutMapping("/{id}/cancel")
    public R<Void> cancel(@PathVariable Long id) {
        transferService.cancelTransfer(id);
        return R.ok();
    }
}
