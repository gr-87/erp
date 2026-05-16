package com.erp.controller;

import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查接口
 */
@Tag(name = "健康检查")
@RestController
public class HealthController {

    @Operation(summary = "健康检查")
    @GetMapping("/health")
    public R<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        data.put("service", "ERP Backend");
        data.put("version", "1.0.0");
        return R.ok(data);
    }

    /**
     * 临时接口：生成 BCrypt 密码哈希（上线前删除）
     */
    @Operation(summary = "生成BCrypt密码哈希")
    @GetMapping("/health/bcrypt")
    public R<Map<String, Object>> generateBcrypt(@RequestParam String password) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode(password);
        
        Map<String, Object> data = new HashMap<>();
        data.put("password", password);
        data.put("bcryptHash", hash);
        data.put("note", "请将此哈希值更新到数据库，然后删除此接口");
        return R.ok(data);
    }
}
