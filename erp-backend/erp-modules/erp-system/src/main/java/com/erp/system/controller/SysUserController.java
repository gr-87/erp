package com.erp.system.controller;

import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import com.erp.common.exception.BusinessException;
import com.erp.system.domain.dto.UserDTO;
import com.erp.system.domain.dto.UserProfileDTO;
import com.erp.system.domain.dto.UserQueryDTO;
import com.erp.system.domain.vo.UserProfileVO;
import com.erp.system.domain.vo.UserVO;
import com.erp.system.service.ISysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户管理控制器
 */
@Tag(name = "用户管理")
@RestController
@RequestMapping("/api/v1/system/users")
public class SysUserController {

    private final ISysUserService userService;

    public SysUserController(ISysUserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "分页查询用户列表")
    @PreAuthorize("hasAuthority('sys:user:list')")
    @GetMapping
    public R<PageResult<UserVO>> list(UserQueryDTO query) {
        return R.ok(userService.queryPage(query));
    }

    @Operation(summary = "获取用户详情")
    @PreAuthorize("hasAuthority('sys:user:list')")
    @GetMapping("/{id}")
    public R<UserVO> getById(@PathVariable Long id) {
        return R.ok(userService.getDetailById(id));
    }

    @Operation(summary = "新增用户")
    @PreAuthorize("hasAuthority('sys:user:add')")
    @PostMapping
    public R<Map<String, Long>> add(@Valid @RequestBody UserDTO userDTO) {
        Long id = userService.addUser(userDTO);
        return R.ok(Map.of("id", id));
    }

    @Operation(summary = "修改用户")
    @PreAuthorize("hasAuthority('sys:user:edit')")
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @Valid @RequestBody UserDTO userDTO) {
        userService.updateUser(id, userDTO);
        return R.ok();
    }

    @Operation(summary = "删除用户")
    @PreAuthorize("hasAuthority('sys:user:delete')")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return R.ok();
    }

    @Operation(summary = "重置密码")
    @PreAuthorize("hasAuthority('sys:user:reset')")
    @PutMapping("/{id}/password/reset")
    public R<?> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return R.ok();
    }

    @Operation(summary = "修改用户状态")
    @PreAuthorize("hasAuthority('sys:user:edit')")
    @PutMapping("/{id}/status")
    public R<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        userService.updateStatus(id, params.get("status"));
        return R.ok();
    }

    @Operation(summary = "获取当前用户个人资料")
    @GetMapping("/profile")
    public R<UserProfileVO> getProfile() {
        return R.ok(userService.getCurrentUserProfile());
    }

    @Operation(summary = "更新当前用户个人资料")
    @PutMapping("/profile")
    public R<?> updateProfile(@Valid @RequestBody UserProfileDTO profileDTO) {
        userService.updateCurrentUserProfile(profileDTO);
        return R.ok();
    }

    @Operation(summary = "更新当前用户头像")
    @PutMapping("/profile/avatar")
    public R<Map<String, String>> updateAvatar(@RequestBody Map<String, String> params) {
        String avatarUrl = params.get("avatar");
        if (avatarUrl == null || avatarUrl.isEmpty()) {
            throw new BusinessException("头像URL不能为空");
        }
        String oldAvatar = userService.updateCurrentUserAvatar(avatarUrl);
        
        Map<String, String> result = new HashMap<>();
        result.put("avatar", avatarUrl);
        result.put("oldAvatar", oldAvatar);
        return R.ok(result);
    }
}
