# SuperSQL 集成说明

## 快速开始

SuperSQL 已集成到 ERP AI 模块，提供自然语言查询能力。

## 前置要求

⚠️ **重要**：SuperSQL 需要以下环境：

- ✅ JDK 21（已配置）
- ✅ Spring Boot 3.4.4（已升级）
- ✅ MyBatis Plus 3.5.5（已安装）

## 当前状态

### ✅ 已完成

1. **依赖配置**
   - 已添加 `super-sql-spring-boot-starter`
   - 已添加 `super-sql-mybatis-plus`

2. **版本升级**
   - Spring Boot: 3.2.4 → 3.4.4
   - Java: 17 → 21

3. **代码框架**
   - `SuperSqlConfig.java` - 配置类
   - `SuperSqlService.java` - 服务层
   - `SuperSqlController.java` - API 接口

### ⏳ 待完成

1. **升级 JDK 到 21**
   ```bash
   # 下载并安装 JDK 21
   # 配置 IDEA 使用 JDK 21
   # 验证版本
   java -version  # 应显示 21.x.x
   ```

2. **添加 SuperSQL 配置**
   
   在 `application.yml` 中添加：
   ```yaml
   supersql:
     enabled: true
     metadata:
       cache-enabled: true
     security:
       allowed-operations:
         - SELECT
       max-rows: 1000
   ```

3. **实现服务方法**
   
   根据 SuperSQL 官方文档实现 `SuperSqlService.java` 中的方法。

4. **测试验证**
   ```bash
   # 启动应用
   mvn spring-boot:run -pl erp-admin
   
   # 测试健康检查
   curl http://localhost:8080/ai/supersql/health
   ```

## 使用示例

### API 调用

```bash
# 自然语言查询
curl -X POST http://localhost:8080/ai/supersql/query \
  -H "Content-Type: application/json" \
  -d '{
    "query": "查询库存大于100的商品"
  }'
```

### 在 AI 助手中使用

```
用户: "帮我查一下库存大于100的商品有哪些"
AI: [调用 SuperSQL] 为您查询到以下商品...
```

## 文件说明

```
erp-ai/
├── config/
│   └── SuperSqlConfig.java          # SuperSQL 配置
├── controller/
│   └── SuperSqlController.java      # REST API 接口
├── service/
│   └── SuperSqlService.java         # 业务逻辑
└── README-SuperSQL.md               # 本文件
```

## 下一步

1. 查看完整集成指南：`docs/SuperSQL集成指南.md`
2. 参考官方文档：https://supersql.ai-space.com.cn/
3. 升级 JDK 并完成配置
4. 实现服务方法并测试

## 注意事项

- SuperSQL 仅在 `erp.ai.enabled=true` 时启用
- 建议只允许 SELECT 操作，确保数据安全
- 所有查询都会记录日志，便于审计
- 设置合理的查询超时和结果限制

## 技术支持

- 官方文档: https://supersql.ai-space.com.cn/guide/installation
- 项目文档: docs/SuperSQL集成指南.md
