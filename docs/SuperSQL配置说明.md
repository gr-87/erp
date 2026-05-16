# SuperSQL 配置说明

## 配置文件位置

`erp-backend/erp-admin/src/main/resources/application.yml`

## 核心配置项

### 1. SuperSQL 基础配置

```yaml
super-sql:
  init-train: true           # 启动时是否初始化训练
  scope: ALONE               # 训练范围
  schemas:
    - schema: erp            # 数据库名称
```

**配置说明**：

- `init-train`: 
  - `true`: 应用启动时自动训练数据库结构（首次启动建议开启）
  - `false`: 不自动训练（生产环境建议关闭，手动训练）

- `scope`:
  - `ALONE`: 只训练指定的数据库（推荐）
  - `ALL`: 训练所有数据库（不推荐，耗时长）

- `schemas`: 指定要训练的数据库列表

### 2. 查询配置

```yaml
super-sql:
  query:
    max-rows: 1000           # 最大返回行数
    timeout: 30000           # 查询超时（毫秒）
```

**配置说明**：

- `max-rows`: 防止查询返回过多数据，保护系统性能
- `timeout`: 查询超时时间，防止慢查询阻塞

### 3. 安全配置

```yaml
super-sql:
  security:
    allowed-operations:
      - SELECT               # 只允许查询操作
    forbidden-tables: []     # 禁止访问的表
```

**配置说明**：

- `allowed-operations`: 允许的 SQL 操作类型
  - 建议只允许 `SELECT`，禁止 `INSERT/UPDATE/DELETE`
  
- `forbidden-tables`: 敏感表黑名单（可选）
  ```yaml
  forbidden-tables:
    - sys_user           # 禁止查询用户表
    - sys_password       # 禁止查询密码表
  ```

### 4. 向量数据库配置（Milvus）

```yaml
spring:
  ai:
    vectorstore:
      milvus:
        client:
          host: 127.0.0.1
          port: 19530
          username: ""
          password: ""
        database-name: default
        collection-name: erp_super_sql
        embedding-dimension: 1536
        index-type: IVF_FLAT
        metric-type: IP
        initialize-schema: true
```

**配置说明**：

SuperSQL 使用向量数据库存储数据库元数据的向量表示，用于语义匹配。

#### 选项 1: 使用 Milvus（推荐）

**安装 Milvus**：

```bash
# 使用 Docker 安装 Milvus Standalone
docker run -d --name milvus-standalone \
  -p 19530:19530 \
  -p 9091:9091 \
  -v milvus-data:/var/lib/milvus \
  milvusdb/milvus:latest standalone
```

**配置参数**：
- `host`: Milvus 服务地址
- `port`: Milvus 端口（默认 19530）
- `embedding-dimension`: 向量维度
  - OpenAI `text-embedding-3-small`: 1536
  - OpenAI `text-embedding-3-large`: 3072
  - 通义千问 `text-embedding-v4`: 1024

#### 选项 2: 使用 Chroma（轻量级）

如果不想安装 Milvus，可以使用 Chroma：

```yaml
spring:
  ai:
    vectorstore:
      chroma:
        client:
          host: localhost
          port: 8000
        collection-name: erp_super_sql
        initialize-schema: true
```

**安装 Chroma**：

```bash
# 使用 Docker 安装 Chroma
docker run -d --name chromadb \
  -p 8000:8000 \
  -v chroma-data:/chroma/chroma \
  chromadb/chroma:latest
```

**添加依赖**（如果使用 Chroma）：

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-chroma-store</artifactId>
</dependency>
```

### 5. Embedding 模型配置

```yaml
spring:
  ai:
    openai:
      embedding:
        options:
          model: text-embedding-3-small
```

**模型选择**：

| 模型 | 维度 | 性能 | 成本 | 推荐场景 |
|------|------|------|------|----------|
| text-embedding-3-small | 1536 | 快 | 低 | 开发/测试 |
| text-embedding-3-large | 3072 | 慢 | 高 | 生产环境 |
| text-embedding-v4 (通义千问) | 1024 | 中 | 低 | 国内部署 |

**使用通义千问 Embedding**：

```yaml
spring:
  ai:
    openai:
      api-key: sk-your-dashscope-key
      base-url: "https://dashscope.aliyuncs.com/compatible-mode"
      embedding:
        options:
          model: text-embedding-v4
    vectorstore:
      milvus:
        embedding-dimension: 1024  # 注意修改维度
```

### 6. 重排序配置（可选）

```yaml
spring:
  ai:
    reranker:
      enabled: false
      model: qwen3-vl-rerank
      base-url: "https://dashscope.aliyuncs.com/api/v1/services/rerank/text-rerank/text-rerank"
      api-key: sk-your-key
```

**配置说明**：

重排序可以提升查询准确度，但会增加响应时间和成本。

- `enabled: false`: 默认关闭
- `enabled: true`: 开启后，会对查询结果进行二次排序

### 7. ERP 自定义配置

```yaml
erp:
  ai:
    enabled: true
    supersql:
      enabled: true          # SuperSQL 功能开关
      cache-enabled: true    # 查询结果缓存
      cache-ttl: 3600        # 缓存时间（秒）
```

**配置说明**：

- `erp.ai.enabled`: 总开关，关闭后所有 AI 功能不可用
- `erp.ai.supersql.enabled`: SuperSQL 独立开关
- `cache-enabled`: 是否缓存查询结果
- `cache-ttl`: 缓存过期时间

## 环境变量配置

为了安全，建议使用环境变量配置敏感信息：

```yaml
spring:
  ai:
    openai:
      api-key: ${AI_API_KEY}
      base-url: ${AI_BASE_URL}
    vectorstore:
      milvus:
        client:
          host: ${MILVUS_HOST:127.0.0.1}
          port: ${MILVUS_PORT:19530}
          username: ${MILVUS_USERNAME:}
          password: ${MILVUS_PASSWORD:}
```

**设置环境变量**：

```bash
# Linux/Mac
export AI_API_KEY=sk-your-key
export AI_BASE_URL=https://api.openai.com
export MILVUS_HOST=127.0.0.1

# Windows
set AI_API_KEY=sk-your-key
set AI_BASE_URL=https://api.openai.com
set MILVUS_HOST=127.0.0.1
```

**IDEA 配置**：

Run → Edit Configurations → Environment Variables:
```
AI_API_KEY=sk-your-key;AI_BASE_URL=https://api.openai.com;MILVUS_HOST=127.0.0.1
```

## 不同环境配置

### 开发环境（application-dev.yml）

```yaml
super-sql:
  init-train: true           # 开发环境自动训练
  query:
    max-rows: 100            # 限制返回行数
    timeout: 10000           # 10秒超时

erp:
  ai:
    supersql:
      cache-enabled: false   # 开发环境不缓存，便于调试
```

### 生产环境（application-prod.yml）

```yaml
super-sql:
  init-train: false          # 生产环境不自动训练
  query:
    max-rows: 1000
    timeout: 30000

erp:
  ai:
    supersql:
      cache-enabled: true    # 生产环境启用缓存
      cache-ttl: 3600
```

## 启动流程

### 首次启动

1. **安装向量数据库**（Milvus 或 Chroma）
2. **配置 application.yml**
3. **设置 `init-train: true`**
4. **启动应用**
   ```bash
   mvn spring-boot:run -pl erp-admin
   ```
5. **等待训练完成**（查看日志）
   ```
   SuperSQL training started for schema: erp
   SuperSQL training completed successfully
   ```

### 后续启动

1. **设置 `init-train: false`**（可选）
2. **启动应用**

## 手动训练

如果不想在启动时自动训练，可以通过 API 手动触发：

```bash
# 训练指定数据库
curl -X POST http://localhost:8080/ai/supersql/train \
  -H "Content-Type: application/json" \
  -d '{"schema": "erp"}'
```

## 故障排查

### 问题 1: 向量数据库连接失败

**错误信息**：`Failed to connect to Milvus`

**解决方案**：
1. 检查 Milvus 是否启动：`docker ps | grep milvus`
2. 检查端口是否开放：`telnet 127.0.0.1 19530`
3. 检查配置是否正确

### 问题 2: Embedding 维度不匹配

**错误信息**：`Dimension mismatch: expected 1536, got 1024`

**解决方案**：
确保 `embedding-dimension` 与 embedding 模型匹配：
- `text-embedding-3-small` → 1536
- `text-embedding-v4` → 1024

### 问题 3: 训练失败

**错误信息**：`Training failed: table not found`

**解决方案**：
1. 检查数据库名称是否正确
2. 检查数据库连接是否正常
3. 查看详细日志

### 问题 4: 查询结果不准确

**解决方案**：
1. 重新训练数据库：`init-train: true`
2. 启用重排序：`reranker.enabled: true`
3. 调整 temperature：降低到 0.3

## 性能优化

1. **启用查询缓存**
   ```yaml
   erp:
     ai:
       supersql:
         cache-enabled: true
         cache-ttl: 3600
   ```

2. **使用更快的 Embedding 模型**
   ```yaml
   spring:
     ai:
       openai:
         embedding:
           options:
             model: text-embedding-3-small
   ```

3. **限制返回行数**
   ```yaml
   super-sql:
     query:
       max-rows: 100
   ```

4. **定期清理向量数据库**
   ```bash
   # 清理过期数据
   curl -X POST http://localhost:8080/ai/supersql/cleanup
   ```

## 参考资源

- SuperSQL 官方文档: https://supersql.ai-space.com.cn/
- Milvus 文档: https://milvus.io/docs
- Chroma 文档: https://docs.trychroma.com/
- Spring AI 文档: https://docs.spring.io/spring-ai/reference/
