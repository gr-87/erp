# SuperSQL 集成指南

## 概述

SuperSQL 已成功引入到 ERP 后端项目中，提供 AI 驱动的自然语言查询能力。

## 已完成的配置

### 1. 依赖管理（pom.xml）

已在父 pom.xml 中添加：

```xml
<!-- SuperSQL 核心依赖 -->
<dependency>
    <groupId>com.aispace.supersql</groupId>
    <artifactId>super-sql-spring-boot-starter</artifactId>
    <version>1.0.0-M1</version>
</dependency>

<!-- SuperSQL MyBatis Plus 集成 -->
<dependency>
    <groupId>com.aispace.supersql</groupId>
    <artifactId>super-sql-mybatis-plus</artifactId>
    <version>1.0.0-M1</version>
</dependency>
```

### 2. 版本升级

为满足 SuperSQL 要求，已升级：

- **Spring Boot**: 3.2.4 → 3.4.4
- **Java**: 17 → 21
- **编译器目标**: 17 → 21

### 3. 项目结构

```
erp-backend/erp-ai/
├── config/
│   ├── SpringAiConfig.java      # Spring AI 配置
│   └── SuperSqlConfig.java      # SuperSQL 配置（新增）
├── controller/
│   └── SuperSqlController.java  # SuperSQL API 接口（新增）
└── service/
    └── SuperSqlService.java     # SuperSQL 服务（新增）
```

## 下一步：完成集成

### 步骤 1: 升级开发环境

**必须先升级 JDK 到 21**：

1. 下载 JDK 21：
   - Oracle JDK: https://www.oracle.com/java/technologies/downloads/#java21
   - OpenJDK: https://adoptium.net/

2. 配置 IDEA：
   - File → Project Structure → Project SDK → 选择 JDK 21
   - File → Settings → Build, Execution, Deployment → Compiler → Java Compiler → Target bytecode version: 21

3. 配置 Maven：
   - 确保 Maven 使用 JDK 21 编译

### 步骤 2: 添加 SuperSQL 配置

在 `application.yml` 中添加 SuperSQL 配置：

```yaml
# SuperSQL 配置
supersql:
  enabled: true
  # 数据库元数据缓存
  metadata:
    cache-enabled: true
    cache-ttl: 3600  # 缓存时间（秒）
  
  # AI 模型配置（复用 Spring AI 配置）
  ai:
    model: ${spring.ai.openai.chat.options.model}
    temperature: 0.3  # 降低温度以提高 SQL 准确性
  
  # 查询安全配置
  security:
    allowed-operations:
      - SELECT  # 只允许查询操作
    max-rows: 1000  # 最大返回行数
    timeout: 30000  # 查询超时（毫秒）
```

### 步骤 3: 实现 SuperSQL 服务

根据 SuperSQL 官方文档，更新 `SuperSqlService.java` 中的 TODO 部分。

参考实现（需根据实际 API 调整）：

```java
@Autowired
private SuperSqlClient superSqlClient;  // SuperSQL 提供的客户端

public List<Map<String, Object>> query(String naturalLanguageQuery) {
    log.info("Executing natural language query: {}", naturalLanguageQuery);
    
    // 调用 SuperSQL API
    SuperSqlResult result = superSqlClient.executeQuery(naturalLanguageQuery);
    
    // 记录生成的 SQL（用于调试和审计）
    log.info("Generated SQL: {}", result.getSql());
    
    return result.getData();
}
```

### 步骤 4: 测试集成

1. **启动应用**：
   ```bash
   cd erp-backend
   mvn clean install
   mvn spring-boot:run -pl erp-admin
   ```

2. **访问 Swagger 文档**：
   ```
   http://localhost:8080/doc.html
   ```

3. **测试 SuperSQL API**：
   
   健康检查：
   ```bash
   curl http://localhost:8080/ai/supersql/health
   ```
   
   自然语言查询：
   ```bash
   curl -X POST http://localhost:8080/ai/supersql/query \
     -H "Content-Type: application/json" \
     -d '{"query": "查询库存大于100的商品"}'
   ```

### 步骤 5: 集成到 AI 助手

在 `ErpTools.java` 中添加 SuperSQL 工具函数：

```java
@Autowired
private SuperSqlService superSqlService;

/**
 * 自然语言查询工具
 */
public Function<NaturalQueryRequest, String> naturalQuery() {
    return request -> {
        try {
            List<Map<String, Object>> result = superSqlService.query(request.query());
            return formatQueryResult(result);
        } catch (Exception e) {
            return "查询失败: " + e.getMessage();
        }
    };
}

public record NaturalQueryRequest(
    @JsonProperty(required = true) 
    @JsonPropertyDescription("自然语言查询语句，如：'查询库存大于100的商品'")
    String query
) {}
```

然后在 `SpringAiConfig.java` 中注册：

```java
FunctionCallback.builder()
    .function("naturalQuery", erpTools.naturalQuery())
    .description("使用自然语言查询数据库，支持复杂的业务查询。当用户的查询需求无法用现有工具满足时使用此函数。")
    .inputType(ErpTools.NaturalQueryRequest.class)
    .build()
```

## 使用场景

### 1. 复杂业务查询

```
用户: "查询本月销售额超过10万的客户"
AI: 调用 naturalQuery("查询本月销售额超过10万的客户")
```

### 2. 多表关联查询

```
用户: "统计每个供应商的采购总额和商品种类数"
AI: 调用 naturalQuery("统计每个供应商的采购总额和商品种类数")
```

### 3. 趋势分析

```
用户: "对比最近三个月的销售趋势"
AI: 调用 naturalQuery("对比最近三个月的销售趋势")
```

## 安全注意事项

1. **只读权限**：SuperSQL 应配置为只允许 SELECT 操作
2. **结果限制**：设置最大返回行数，防止大数据量查询
3. **查询审计**：记录所有生成的 SQL 语句
4. **权限控制**：根据用户角色限制可查询的表
5. **超时保护**：设置查询超时时间

## 性能优化

1. **元数据缓存**：启用数据库元数据缓存
2. **查询缓存**：对常见查询结果进行缓存
3. **索引优化**：确保数据库表有适当的索引
4. **分页查询**：对大结果集使用分页

## 故障排查

### 问题 1: 依赖下载失败

**解决方案**：
```xml
<!-- 在 pom.xml 中添加 SuperSQL 仓库 -->
<repositories>
    <repository>
        <id>supersql</id>
        <name>SuperSQL Repository</name>
        <url>https://maven.supersql.ai-space.com.cn/repository/maven-public/</url>
    </repository>
</repositories>
```

### 问题 2: JDK 版本不兼容

**错误信息**：`Unsupported class file major version 65`

**解决方案**：
- 确保 IDEA 和 Maven 都使用 JDK 21
- 清理并重新编译：`mvn clean install`

### 问题 3: Spring Boot 版本冲突

**解决方案**：
- 检查所有子模块是否继承了正确的父 pom 版本
- 运行 `mvn dependency:tree` 检查依赖冲突

## 参考资源

- SuperSQL 官方文档: https://supersql.ai-space.com.cn/
- Spring AI 文档: https://docs.spring.io/spring-ai/reference/
- MyBatis Plus 文档: https://baomidou.com/

## 联系支持

如遇到问题，请：
1. 查看 SuperSQL 官方文档
2. 检查日志文件：`erp-backend/logs/`
3. 联系 SuperSQL 技术支持
