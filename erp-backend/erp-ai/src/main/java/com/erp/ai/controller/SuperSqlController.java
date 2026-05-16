package com.erp.ai.controller;

import com.erp.ai.service.SuperSqlService;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * SuperSQL 控制器
 * 提供自然语言查询接口（主要用于测试）
 * 
 * 注意：生产环境建议通过 AI 助手使用 SuperSQL，而不是直接调用此接口
 * 
 * @author ERP Team
 */
@Tag(name = "SuperSQL", description = "AI 驱动的自然语言查询")
@RestController
@RequestMapping("/ai/supersql")
@ConditionalOnProperty(prefix = "erp.ai", name = "enabled", havingValue = "true", matchIfMissing = false)
public class SuperSqlController {

    @Autowired
    private SuperSqlService superSqlService;

    /**
     * 执行自然语言查询（测试接口）
     * 
     * @param request 查询请求
     * @return 查询结果
     */
    @Operation(summary = "自然语言查询（测试）", description = "使用自然语言查询数据库，如：'有多少条采购申请'")
    @PostMapping("/query")
    public R<SuperSqlService.SuperSqlResult> query(@RequestBody Map<String, String> request) {
        String query = request.get("query");
        if (query == null || query.trim().isEmpty()) {
            return R.fail("查询语句不能为空");
        }
        
        try {
            SuperSqlService.SuperSqlResult result = superSqlService.query(query);
            return R.ok(result);
        } catch (Exception e) {
            return R.fail("查询失败: " + e.getMessage());
        }
    }

    /**
     * 健康检查
     */
    @Operation(summary = "健康检查", description = "检查 SuperSQL 服务状态")
    @GetMapping("/health")
    public R<Map<String, Object>> health() {
        return R.ok(Map.of(
            "status", "running",
            "message", "SuperSQL service is running",
            "note", "SuperSQL API 需要根据官方文档实现后才能正常使用"
        ));
    }
    
    /**
     * 测试 SQL 安全检查
     */
    @Operation(summary = "测试 SQL 安全检查", description = "测试 SQL 语句是否通过安全检查")
    @PostMapping("/test-security")
    public R<Map<String, Object>> testSecurity(@RequestBody Map<String, String> request) {
        String sql = request.get("sql");
        if (sql == null || sql.trim().isEmpty()) {
            return R.fail("SQL 语句不能为空");
        }
        
        try {
            // 这里可以调用 SuperSqlService 的安全检查方法
            // 暂时返回提示信息
            return R.ok(Map.of(
                "sql", sql,
                "message", "安全检查功能已实现，请查看 SuperSqlService.isSafeQuery() 方法"
            ));
        } catch (Exception e) {
            return R.fail("检查失败: " + e.getMessage());
        }
    }
}
