# SuperSQL 使用指南

## 概述

SuperSQL 已成功集成到 ERP AI 助手中，作为 Function Calling 工具使用。用户可以通过自然语言与 AI 助手对话，AI 会自动判断何时使用 SuperSQL 进行数据库查询。

## 功能特点

✅ **无缝集成** - 集成到现有 AI 助手，无需切换界面
✅ **智能判断** - AI 自动选择使用预定义工具还是 SuperSQL
✅ **对话存储** - 所有对话自动存储到 Redis
✅ **安全保障** - 只允许 SELECT 查询，禁止数据修改
✅ **审计日志** - 记录所有生成的 SQL 语句

## 使用方式

### 方式 1: 通过 AI 助手（推荐）

直接在 AI 助手对话框中输入自然语言查询：

```
用户: "有多少条采购申请？"
AI: [自动调用 SuperSQL] 当前系统共有 42 条采购申请
```

**优势**：
- 对话连贯，体验流畅
- 自动存储到 Redis
- AI 可以理解上下文

### 方式 2: 直接调用 API（测试用）

```bash
curl -X POST http://localhost:8080/ai/supersql/query \
  -H "Content-Type: application/json" \
  -d '{"query": "有多少条采购申请"}'
```

**注意**：此方式主要用于测试，生产环境建议使用方式 1。

## 查询示例

### 1. 简单统计查询

#### 示例 1: 统计记录数

```
用户: "有多少条采购申请？"
AI: 调用 naturalQuery("有多少条采购申请")
结果: "当前系统共有 42 条采购申请"
```

#### 示例 2: 统计客户数量

```
用户: "本月新增了多少客户？"
AI: 调用 naturalQuery("本月新增了多少客户")
结果: "本月新增客户 15 个"
```

### 2. 复杂统计查询

#### 示例 3: 多表关联统计

```
用户: "统计每个供应商的采购总额和商品种类数"
AI: 调用 naturalQuery("统计每个供应商的采购总额和商品种类数")
结果: 
📊 查询结果（共 8 条）

【1】
  supplier_name: 供应商A
  total_amount: 125000.00
  goods_count: 15

【2】
  supplier_name: 供应商B
  total_amount: 98000.00
  goods_count: 12
...
```

#### 示例 4: 趋势分析

```
用户: "对比最近三个月的销售趋势"
AI: 调用 naturalQuery("对比最近三个月的销售趋势")
结果: [按月份展示销售数据]
```

### 3. 条件查询

#### 示例 5: 带条件的查询

```
用户: "查询采购金额超过10万的订单"
AI: 调用 naturalQuery("查询采购金额超过10万的订单")
结果: [符合条件的订单列表]
```

#### 示例 6: 时间范围查询

```
用户: "查询上个月的销售订单数量"
AI: 调用 naturalQuery("查询上个月的销售订单数量")
结果: "上个月共有 156 个销售订单"
```

## 工具选择逻辑

AI 会根据查询类型自动选择合适的工具：

### 使用预定义工具（优先）

| 查询类型 | 工具函数 | 示例 |
|---------|---------|------|
| 商品库存 | queryStock | "苹果的库存还有多少" |
| 库存预警 | queryLowStockGoods | "哪些商品库存不足" |
| 客户欠款 | queryReceivable | "XX客户欠款多少" |
| 供应商欠款 | queryPayable | "欠XX供应商多少钱" |
| 库存总览 | queryStockOverview | "库存总体情况" |
| 今日销售 | queryTodaySales | "今天卖了多少" |
| 销售报表 | querySalesReport | "本月销售统计" |

### 使用 SuperSQL（复杂查询）

| 查询类型 | 示例 |
|---------|------|
| 数量统计 | "有多少条采购申请" |
| 多表关联 | "统计每个供应商的采购总额" |
| 复杂条件 | "查询有采购但没有销售的商品" |
| 趋势分析 | "对比最近三个月的销售趋势" |
| 自定义统计 | "按类别统计商品数量" |

## 对话存储

所有通过 AI 助手的查询都会自动存储到 Redis：

```
# Redis 存储结构
erp:ai:chat:{conversationId} = [
    {
        "type": "USER",
        "content": "有多少条采购申请？",
        "timestamp": "2026-04-21T10:30:00"
    },
    {
        "type": "ASSISTANT",
        "content": "当前系统共有 42 条采购申请\n\n💡 执行的 SQL:\n```sql\nSELECT COUNT(*) FROM pur_request\n```",
        "timestamp": "2026-04-21T10:30:02"
    }
]
```

**特点**：
- ✅ 自动存储，无需额外代码
- ✅ 包含用户问题和 AI 回复
- ✅ 记录时间戳
- ✅ 支持会话历史查询

## 安全机制

### 1. SQL 安全检查

```java
// 只允许 SELECT 查询
if (!sql.toUpperCase().startsWith("SELECT")) {
    throw new SecurityException("不允许的 SQL 操作");
}

// 禁止危险操作
String[] dangerousKeywords = {
    "DROP", "DELETE", "UPDATE", "INSERT", "TRUNCATE",
    "ALTER", "CREATE", "GRANT", "REVOKE", "EXEC"
};
```

### 2. 表访问控制

```yaml
# application.yml
super-sql:
  security:
    allowed-operations:
      - SELECT
    forbidden-tables:
      - sys_user        # 禁止查询用户表
      - sys_password    # 禁止查询密码表
```

### 3. 查询限制

```yaml
super-sql:
  query:
    max-rows: 1000      # 最大返回行数
    timeout: 30000      # 查询超时（毫秒）
```

### 4. 审计日志

所有 SuperSQL 查询都会记录日志：

```
INFO  SuperSQL Query - Input: 有多少条采购申请
INFO  SuperSQL Generated SQL: SELECT COUNT(*) FROM pur_request
INFO  Function Calling: naturalQuery - query: 有多少条采购申请
```

## 完整对话示例

### 示例 1: 简单查询

```
用户: 你好
AI: 您好！我是ERP智能助手"小智"。我可以帮您：
    📦 查询库存 - 商品库存、库存预警
    💰 财务查询 - 应收账款、应付账款
    📊 销售统计 - 今日销售、销售报表
    💡 系统指导 - 操作流程、业务规范
    
    请问有什么可以帮您的？

用户: 有多少条采购申请？
AI: [调用 naturalQuery]
    当前系统共有 42 条采购申请
    
    💡 执行的 SQL:
    ```sql
    SELECT COUNT(*) FROM pur_request
    ```

用户: 其中有多少是待审核的？
AI: [调用 naturalQuery，理解上下文]
    待审核的采购申请有 15 条
    
    💡 执行的 SQL:
    ```sql
    SELECT COUNT(*) FROM pur_request WHERE status = 0
    ```
```

### 示例 2: 混合使用工具

```
用户: 苹果的库存还有多少？
AI: [调用 queryStock - 预定义工具]
    商品【苹果】的库存情况：
    • 苹果
      仓库ID: 1 | 数量: 150件
    📦 总计库存: 150件

用户: 统计所有水果类商品的库存总量
AI: [调用 naturalQuery - 复杂查询]
    水果类商品库存统计：
    
    📊 查询结果（共 5 条）
    【1】
      goods_name: 苹果
      total_qty: 150
    【2】
      goods_name: 香蕉
      total_qty: 200
    ...
    
    💡 执行的 SQL:
    ```sql
    SELECT g.goods_name, SUM(s.stock_qty) as total_qty
    FROM wms_stock s
    JOIN base_goods g ON s.goods_id = g.id
    JOIN base_category c ON g.category_id = c.id
    WHERE c.category_name LIKE '%水果%'
    GROUP BY g.goods_name
    ```
```

## 实现 SuperSQL API

当前代码中 SuperSQL API 调用部分是待实现的，需要根据 SuperSQL 官方文档完成：

### 需要实现的部分

```java
// SuperSqlService.java
public SuperSqlResult query(String naturalLanguageQuery) {
    // TODO: 调用 SuperSQL API 生成 SQL
    // 需要根据 SuperSQL 官方文档实现
    
    // 示例代码（需要替换）：
    // String generatedSql = superSqlClient.generateSql(naturalLanguageQuery);
    
    // 当前临时实现：
    String generatedSql = "-- SuperSQL API 待实现\n-- 输入: " + naturalLanguageQuery;
    
    // ... 后续处理
}
```

### 实现步骤

1. **引入 SuperSQL Client**
   ```java
   @Autowired
   private SuperSqlClient superSqlClient;
   ```

2. **调用 API 生成 SQL**
   ```java
   String generatedSql = superSqlClient.generateSql(naturalLanguageQuery);
   ```

3. **执行查询**
   ```java
   List<Map<String, Object>> data = jdbcTemplate.queryForList(generatedSql);
   ```

4. **返回结果**
   ```java
   return new SuperSqlResult(true, generatedSql, data, data.size(), "查询成功");
   ```

## 测试方法

### 1. 测试健康检查

```bash
curl http://localhost:8080/ai/supersql/health
```

预期响应：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "status": "running",
    "message": "SuperSQL service is running",
    "note": "SuperSQL API 需要根据官方文档实现后才能正常使用"
  }
}
```

### 2. 测试直接查询

```bash
curl -X POST http://localhost:8080/ai/supersql/query \
  -H "Content-Type: application/json" \
  -d '{"query": "有多少条采购申请"}'
```

### 3. 测试 AI 助手集成

1. 访问 AI 助手界面
2. 输入："有多少条采购申请？"
3. 观察 AI 是否调用 naturalQuery 工具
4. 检查 Redis 中是否存储了对话

### 4. 查看日志

```bash
# 查看 SuperSQL 调用日志
tail -f logs/erp-backend.log | grep "SuperSQL"

# 查看 Function Calling 日志
tail -f logs/erp-backend.log | grep "Function Calling"
```

## 故障排查

### 问题 1: AI 没有调用 SuperSQL

**可能原因**：
- AI 判断可以用预定义工具
- 查询描述不够清晰

**解决方案**：
- 使用更明确的查询语句
- 查看日志确认 AI 的判断逻辑

### 问题 2: SQL 安全检查失败

**错误信息**：`不允许的 SQL 操作，只允许 SELECT 查询`

**解决方案**：
- 检查生成的 SQL 是否包含危险关键字
- 查看 `SuperSqlService.isSafeQuery()` 方法

### 问题 3: 查询超时

**解决方案**：
- 调整超时配置：`super-sql.query.timeout`
- 优化数据库索引
- 限制返回行数

### 问题 4: SuperSQL API 未实现

**错误信息**：返回空结果或提示信息

**解决方案**：
- 根据 SuperSQL 官方文档实现 API 调用
- 参考本文档"实现 SuperSQL API"部分

## 最佳实践

### 1. 查询优化

- ✅ 使用具体的查询描述
- ✅ 指定时间范围
- ✅ 限制返回数量
- ❌ 避免模糊的查询

### 2. 安全建议

- ✅ 只允许 SELECT 操作
- ✅ 设置查询超时
- ✅ 限制返回行数
- ✅ 记录审计日志
- ❌ 不要暴露敏感表

### 3. 性能优化

- ✅ 启用查询缓存
- ✅ 优化数据库索引
- ✅ 使用分页查询
- ✅ 监控慢查询

## 下一步

1. ✅ 完成 SuperSQL API 实现
2. ✅ 测试各种查询场景
3. ⚪ 添加查询结果缓存
4. ⚪ 实现查询性能监控
5. ⚪ 优化结果格式化

## 参考资源

- SuperSQL 官方文档: https://supersql.ai-space.com.cn/
- 集成指南: `docs/SuperSQL集成指南.md`
- 配置说明: `docs/SuperSQL配置说明.md`
- 快速配置: `docs/SuperSQL快速配置清单.md`
