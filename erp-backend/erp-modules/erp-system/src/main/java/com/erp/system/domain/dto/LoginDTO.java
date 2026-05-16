package com.erp.system.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求 DTO
 */
@Data
@Schema(description = "登录请求")
public class LoginDTO {

    @Schema(description = "用户名", required = true)
    @NotBlank(message = "用户名不能为空")
    private String username;

    @Schema(description = "密码(MD5加密后)", required = true)
    @NotBlank(message = "密码不能为空")
    private String password;

    @Schema(description = "验证码ID")
    private String captchaId;

    @Schema(description = "验证码")
    private String captchaCode;

    @Schema(description = "记住我")
    private Boolean rememberMe = false;
}
