# SuperSQL 快速配置清单

## ✅ 配置检查清单

### 第一步：环境准备

- [ ] **JDK 21 已安装**
  ```bash
  java -version  # 应显示 21.x.x
  ```

- [ ] **Maven 配置正确**
  ```bash
  mvn -version  # 应使用 JDK 21
  ```

- [ ] **数据库可访问**
  ```bash
  mysql -h 127.0.0.1 -u root -p erp
  ```

### 第二步：向量数据库（二选一）

#### 选项 A: Milvus（推荐）

- [ ] **安装 Milvus**
  ```bash
  docker run -d --name milvus-standalone \
    -p 19530:19530 \
    -p 9091:9091 \
    -v milvus-data:/var/lib/milvus \
    milvusdb/milvus:latest standalone
  ```

- [ ] **验证 Milvus 运行**
  ```bash
  docker ps | grep milvus
  curl http://localhost:9091/healthz
  ```

- [ ] **配置 application.yml**
  ```yaml
  spring:
    ai:
      vectorstore:
        milvus:
          client:
            host: 127.0.0.1
            port: 19530
  ```

#### 选项 B: Chroma（轻量级）

- [ ] **安装 Chroma**
  ```bash
  docker run -d --name chromadb \
    -p 8000:8000 \
    -v chroma-data:/chroma/chroma \
    chromadb/chroma:latest
  ```

- [ ] **添加依赖到 pom.xml**
  ```xml
  <dependency>
      <groupId>org.springframework.ai</groupId>
      <artifactId>spring-ai-chroma-store</artifactId>
  </dependency>
  ```

- [ ] **配置 application.yml**
  ```yaml
  spring:
    ai:
      vectorstore:
        chroma:
          client:
            host: localhost
            port: 8000
  ```

### 第三步：配置文件

- [ ] **检查 application.yml 配置**
  
  必需配置项：
  ```yaml
  # 1. 数据库配置
  spring:
    datasource:
      url: jdbc:mysql://127.0.0.1/erp?...
      username: root
      password: 123456
  
  # 2. AI 模型配置
  spring:
    ai:
      openai:
        api-key: sk-your-key
        base-url: https://api.openai.com
        embedding:
          options:
            model: text-embedding-3-small
  
  # 3. 向量数据库配置
  spring:
    ai:
      vectorstore:
        milvus:  # 或 chroma
          # ... 配置
  
  # 4. SuperSQL 配置
  super-sql:
    init-train: true
    scope: ALONE
    schemas:
      - schema: erp
  
  # 5. ERP 配置
  erp:
    ai:
      enabled: true
      supersql:
        enabled: true
  ```

### 第四步：依赖检查

- [ ] **检查 pom.xml 依赖**
  ```xml
  <!-- SuperSQL 核心 -->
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

- [ ] **刷新 Maven 依赖**
  ```bash
  mvn clean install
  ```

### 第五步：启动测试

- [ ] **启动应用**
  ```bash
  cd erp-backend
  mvn spring-boot:run -pl erp-admin
  ```

- [ ] **检查启动日志**
  
  应该看到：
  ```
  ✓ SuperSQL initialized successfully
  ✓ SuperSQL training started for schema: erp
  ✓ SuperSQL training completed successfully
  ```

- [ ] **测试健康检查**
  ```bash
  curl http://localhost:8080/ai/supersql/health
  ```
  
  预期响应：
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": "SuperSQL service is running"
  }
  ```

- [ ] **测试查询功能**
  ```bash
  curl -X POST http://localhost:8080/ai/supersql/query \
    -H "Content-Type: application/json" \
    -d '{"query": "查询所有商品"}'
  ```

### 第六步：集成验证

- [ ] **访问 Swagger 文档**
  ```
  http://localhost:8080/doc.html
  ```

- [ ] **在 AI 助手中测试**
  ```
  用户: "帮我查询库存大于100的商品"
  AI: [应该能够调用 SuperSQL 并返回结果]
  ```

## 🔧 常见问题快速修复

### 问题 1: 端口被占用

```bash
# 修改 application.yml 中的端口
server:
  port: 8081  # 改为其他端口
```

### 问题 2: 向量数据库连接失败

```bash
# 检查 Docker 容器
docker ps -a | grep milvus

# 重启容器
docker restart milvus-standalone

# 查看日志
docker logs milvus-standalone
```

### 问题 3: 依赖下载失败

```xml
<!-- 在 pom.xml 中添加仓库 -->
<repositories>
    <repository>
        <id>aliyun</id>
        <url>https://maven.aliyun.com/repository/public</url>
    </repository>
    <repository>
        <id>spring-milestones</id>
        <url>https://repo.spring.io/milestone</url>
    </repository>
</repositories>
```

### 问题 4: 训练失败

```yaml
# 检查数据库名称是否正确
super-sql:
  schemas:
    - schema: erp  # 确保这是正确的数据库名

# 检查数据库连接
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1/erp?...  # 确保数据库名一致
```

### 问题 5: Embedding 维度不匹配

```yaml
# 确保维度与模型匹配
spring:
  ai:
    openai:
      embedding:
        options:
          model: text-embedding-3-small  # 1536 维
    vectorstore:
      milvus:
        embedding-dimension: 1536  # 必须匹配
```

## 📝 配置模板

### 最小配置（开发环境）

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://127.0.0.1/erp?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: 123456
  
  ai:
    openai:
      api-key: sk-your-key
      base-url: https://api.openai.com
      embedding:
        options:
          model: text-embedding-3-small
    
    vectorstore:
      milvus:
        client:
          host: 127.0.0.1
          port: 19530
        collection-name: erp_super_sql
        embedding-dimension: 1536
        initialize-schema: true

super-sql:
  init-train: true
  scope: ALONE
  schemas:
    - schema: erp

erp:
  ai:
    enabled: true
    supersql:
      enabled: true
```

### 完整配置（生产环境）

参考 `erp-backend/erp-admin/src/main/resources/application.yml`

## 🚀 下一步

配置完成后：

1. 查看完整文档：`docs/SuperSQL配置说明.md`
2. 查看集成指南：`docs/SuperSQL集成指南.md`
3. 实现服务方法：`erp-backend/erp-ai/src/main/java/com/erp/ai/service/SuperSqlService.java`
4. 测试 API 接口

## 📞 获取帮助

- SuperSQL 官方文档: https://supersql.ai-space.com.cn/
- 项目文档目录: `docs/`
- 示例配置: `erp-backend/application.yml`
