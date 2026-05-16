package com.erp.purchase.controller;

import com.erp.common.result.R;
import com.erp.common.result.PageResult;
import com.erp.purchase.domain.dto.PurReturnDTO;
import com.erp.purchase.domain.dto.PurReturnQueryDTO;
import com.erp.purchase.domain.vo.PurReturnDetailVO;
import com.erp.purchase.domain.vo.PurReturnVO;
import com.erp.purchase.service.IPurReturnService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 采购退货控制器
 */
@Tag(name = "采购退货")
@RestController
@RequestMapping("/api/v1/purchase/returns")
public class PurReturnController {

    private final IPurReturnService returnService;

    public PurReturnController(IPurReturnService returnService) {
        this.returnService = returnService;
    }

    @Operation(summary = "分页查询采购退货列表")
    @PreAuthorize("hasAuthority('pur:return:list')")
    @GetMapping
    public R<PageResult<PurReturnVO>> list(PurReturnQueryDTO query) {
        return R.ok(returnService.queryPage(query));
    }

    @Operation(summary = "获取采购退货详情")
    @PreAuthorize("hasAuthority('pur:return:list')")
    @GetMapping("/{id}")
    public R<PurReturnDetailVO> getById(@PathVariable Long id) {
        return R.ok(returnService.getDetailById(id));
    }

    @Operation(summary = "新增采购退货单")
    @PreAuthorize("hasAuthority('pur:return:add')")
    @PostMapping
    public R<Long> add(@Valid @RequestBody PurReturnDTO dto) {
        return R.ok(returnService.addReturn(dto));
    }

    @Operation(summary = "确认采购退货")
    @PreAuthorize("hasAuthority('pur:return:confirm')")
    @PutMapping("/{id}/confirm")
    public R<Void> confirm(@PathVariable Long id) {
        returnService.confirmReturn(id);
        return R.ok();
    }

    @Operation(summary = "删除采购退货单")
    @PreAuthorize("hasAuthority('pur:return:delete')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        returnService.deleteReturn(id);
        return R.ok();
    }
}
