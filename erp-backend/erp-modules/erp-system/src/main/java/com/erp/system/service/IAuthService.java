package com.erp.system.service;

import com.erp.system.domain.dto.LoginDTO;
import com.erp.system.domain.vo.CaptchaVO;
import com.erp.system.domain.vo.LoginVO;
import com.erp.system.domain.vo.UserInfoVO;

import java.util.Map;

/**
 * 认证服务接口
 */
public interface IAuthService {

    /**
     * 用户登录
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 刷新 Token
     */
    Map<String, Object> refreshToken(String refreshToken);

    /**
     * 用户登出
     */
    void logout();

    /**
     * 获取当前用户信息
     */
    UserInfoVO getCurrentUserInfo();

    /**
     * 生成验证码
     */
    CaptchaVO generateCaptcha();
}
