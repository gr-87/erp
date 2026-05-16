package com.erp.system.controller;

import com.erp.common.result.R;
import com.erp.system.domain.dto.LoginDTO;
import com.erp.system.domain.vo.CaptchaVO;
import com.erp.system.domain.vo.LoginVO;
import com.erp.system.domain.vo.UserInfoVO;
import com.erp.system.service.IAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 */
@Tag(name = "认证管理", description = "登录、登出、刷新Token等")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final IAuthService authService;

    public AuthController(IAuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "获取验证码")
    @GetMapping("/captcha")
    public R<CaptchaVO> getCaptcha() {
        return R.ok(authService.generateCaptcha());
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public R<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        return R.ok(authService.login(loginDTO));
    }

    @Operation(summary = "刷新Token")
    @PostMapping("/refresh")
    public R<Map<String, Object>> refresh(@RequestBody Map<String, String> params) {
        String refreshToken = params.get("refreshToken");
        return R.ok(authService.refreshToken(refreshToken));
    }

    @Operation(summary = "用户登出")
    @PostMapping("/logout")
    public R<Void> logout() {
        authService.logout();
        return R.ok();
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/userinfo")
    public R<UserInfoVO> getUserInfo() {
        return R.ok(authService.getCurrentUserInfo());
    }
}
