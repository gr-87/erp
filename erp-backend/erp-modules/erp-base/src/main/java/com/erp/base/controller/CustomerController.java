package com.erp.base.controller;

import com.erp.base.domain.dto.CustomerDTO;
import com.erp.base.domain.dto.CustomerQueryDTO;
import com.erp.base.domain.entity.BaseCustomer;
import com.erp.base.service.ICustomerService;
import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客户控制器
 */
@Tag(name = "客户管理")
@RestController
@RequestMapping("/api/v1/base/customers")
public class CustomerController {

    private final ICustomerService customerService;

    public CustomerController(ICustomerService customerService) {
        this.customerService = customerService;
    }

    @Operation(summary = "分页查询客户列表")
    @PreAuthorize("hasAuthority('base:customer:list')")
    @GetMapping
    public R<PageResult<BaseCustomer>> list(CustomerQueryDTO query) {
        return R.ok(customerService.queryPage(query));
    }

    @Operation(summary = "获取所有客户(下拉选择用)")
    @GetMapping("/all")
    public R<List<BaseCustomer>> listAll() {
        return R.ok(customerService.listAllEnabled());
    }

    @Operation(summary = "获取客户详情")
    @PreAuthorize("hasAuthority('base:customer:list')")
    @GetMapping("/{id}")
    public R<BaseCustomer> getById(@PathVariable Long id) {
        return R.ok(customerService.getById(id));
    }

    @Operation(summary = "新增客户")
    @PreAuthorize("hasAuthority('base:customer:add')")
    @PostMapping
    public R<?> add(@Valid @RequestBody CustomerDTO dto) {
        customerService.addCustomer(dto);
        return R.ok();
    }

    @Operation(summary = "修改客户")
    @PreAuthorize("hasAuthority('base:customer:edit')")
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @Valid @RequestBody CustomerDTO dto) {
        customerService.updateCustomer(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除客户")
    @PreAuthorize("hasAuthority('base:customer:delete')")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return R.ok();
    }
}
