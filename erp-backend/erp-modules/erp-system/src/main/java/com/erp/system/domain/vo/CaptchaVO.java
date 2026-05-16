package com.erp.system.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 验证码 VO
 */
@Data
@Schema(description = "验证码响应")
public class CaptchaVO {

    @Schema(description = "验证码ID")
    private String captchaId;

    @Schema(description = "验证码图片(Base64)")
    private String captchaImage;
}
