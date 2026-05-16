# ERP智能助手功能规划与设计文档

## 一、项目背景

### 1.1 参考项目分析（heima-ai）

通过学习 `heima-ai` 项目，总结其核心实现方式：

| 技术点 | 实现方式 |
|--------|----------|
| AI框架 | Spring AI 1.0.0-M6 |
| 模型支持 | Ollama (本地) + OpenAI (云端) |
| 对话记忆 | InMemoryChatMemory / RedisChatMemory |
| 会话管理 | ChatHistoryRepository 接口 |
| 流式响应 | Flux<String> 响应式编程 |
| 多模态 | 支持图片等多媒体输入 |

### 1.2 当前ERP系统AI模块现状

你们的 ERP 系统已经有了基础的 AI 模块（`erp-ai`），具备以下能力：

- ✅ Spring AI + OpenAI 集成
- ✅ Redis 对话记忆存储
- ✅ 流式对话支持
- ✅ 前端聊天抽屉组件
- ✅ 条件化启用（`erp.ai.enabled`）
- ✅ 业务工具函数（ErpTools）

**待完善的功能：**
- ❌ 工具函数未接入 ChatClient
- ❌ 缺少会话历史管理
- ❌ 缺少 RAG 知识库检索
- ❌ 缺少多模态支持
- ❌ 前端未使用流式响应

---

## 二、功能规划

### 2.1 核心功能模块

```
┌─────────────────────────────────────────────────────────────┐
│                    ERP 智能助手架构                          │
├─────────────────────────────────────────────────────────────┤
│  前端层                                                      │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐         │
│  │ 聊天抽屉    │  │ 会话历史    │  │ 快捷问答    │         │
│  └─────────────┘  └─────────────┘  └─────────────┘         │
├─────────────────────────────────────────────────────────────┤
│  后端层                                                      │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐         │
│  │ ChatClient  │  │ 工具函数    │  │ RAG检索     │         │
│  │ (对话核心)  │  │ (业务查询)  │  │ (知识库)    │         │
│  └─────────────┘  └─────────────┘  └─────────────┘         │
│  ┌─────────────┐  ┌─────────────┐                          │
│  │ 对话记忆    │  │ 会话管理    │                          │
│  │ (Redis)     │  │ (历史记录)  │                          │
│  └─────────────┘  └─────────────┘                          │
├─────────────────────────────────────────────────────────────┤
│  数据层                                                      │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐         │
│  │ MySQL       │  │ Redis       │  │ 向量数据库  │         │
│  │ (业务数据)  │  │ (对话缓存)  │  │ (知识向量)  │         │
│  └─────────────┘  └─────────────┘  └─────────────┘         │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 功能清单

| 优先级 | 功能模块 | 描述 | 状态 |
|--------|----------|------|------|
| P0 | 工具函数集成 | 将 ErpTools 接入 ChatClient，实现业务数据查询 | 待开发 |
| P0 | 流式响应优化 | 前端使用 SSE 实现打字机效果 | 待开发 |
| P1 | 会话历史管理 | 支持查看、切换、删除历史会话 | 待开发 |
| P1 | RAG知识库 | 基于向量检索的知识问答 | 待开发 |
| P2 | 多模态支持 | 支持图片识别（如发票、单据） | 待开发 |
| P2 | 语音交互 | 语音输入/输出 | 待开发 |

---

## 三、技术方案设计

### 3.1 工具函数集成（Function Calling）

**目标：** 让 AI 能够调用业务接口查询实时数据

**修改文件：** `SpringAiConfig.java`

```java
@Bean
public ChatClient chatClient(ChatModel chatModel, 
                             RedisChatMemory redisChatMemory,
                             ErpTools erpTools) {
    return ChatClient.builder(chatModel)
            .defaultSystem(getSystemPrompt())
            .defaultAdvisors(new MessageChatMemoryAdvisor(redisChatMemory))
            .defaultFunctions(
                FunctionCallback.builder()
                    .function("queryStock", erpTools.queryStock())
                    .description("查询指定商品的库存数量")
                    .inputType(ErpTools.StockQueryRequest.class)
                    .build(),
                FunctionCallback.builder()
                    .function("queryLowStockGoods", erpTools.queryLowStockGoods())
                    .description("查询库存预警商品列表")
                    .inputType(ErpTools.EmptyRequest.class)
                    .build(),
                FunctionCallback.builder()
                    .function("queryReceivable", erpTools.queryReceivable())
                    .description("查询客户应收账款")
                    .inputType(ErpTools.CustomerQueryRequest.class)
                    .build(),
                FunctionCallback.builder()
                    .function("queryPayable", erpTools.queryPayable())
                    .description("查询供应商应付账款")
                    .inputType(ErpTools.SupplierQueryRequest.class)
                    .build(),
                FunctionCallback.builder()
                    .function("queryStockOverview", erpTools.queryStockOverview())
                    .description("查询库存总览统计")
                    .inputType(ErpTools.EmptyRequest.class)
                    .build()
            )
            .build();
}
```

**扩展工具函数：**

```java
// 新增工具函数示例
public Function<DateRangeRequest, String> querySalesReport() {
    return request -> {
        // 查询销售报表数据
        // 返回格式化的销售统计信息
    };
}

public Function<OrderQueryRequest, String> queryOrderStatus() {
    return request -> {
        // 查询订单状态
    };
}

public record DateRangeRequest(String startDate, String endDate) {}
public record OrderQueryRequest(String orderNo) {}
```

### 3.2 会话历史管理

**新增接口：**

```java
// ChatHistoryRepository.java
public interface ChatHistoryRepository {
    void save(String userId, String chatId, String title);
    List<ChatHistoryVO> getChatList(String userId);
    void delete(String userId, String chatId);
    void rename(String userId, String chatId, String newTitle);
}

// ChatHistoryVO.java
@Data
public class ChatHistoryVO {
    private String chatId;
    private String title;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
```

**Redis 存储结构：**

```
erp:ai:history:{userId}  -> ZSET (chatId, timestamp)
erp:ai:chat:{chatId}     -> LIST (messages)
erp:ai:title:{chatId}    -> STRING (title)
```

**新增 Controller：**

```java
@RestController
@RequestMapping("/api/v1/ai/history")
public class ChatHistoryController {
    
    @GetMapping
    public R<List<ChatHistoryVO>> getChatList() {
        Long userId = SecurityUtils.getUserId();
        return R.ok(chatHistoryService.getChatList(userId.toString()));
    }
    
    @DeleteMapping("/{chatId}")
    public R<Void> deleteChat(@PathVariable String chatId) {
        chatHistoryService.delete(SecurityUtils.getUserId().toString(), chatId);
        return R.ok();
    }
    
    @GetMapping("/{chatId}/messages")
    public R<List<MessageVO>> getMessages(@PathVariable String chatId) {
        return R.ok(chatHistoryService.getMessages(chatId));
    }
}
```

### 3.3 RAG 知识库检索

**依赖添加：**

```xml
<!-- pom.xml -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-pgvector-store-spring-boot-starter</artifactId>
</dependency>
<!-- 或使用 Redis 向量存储 -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-redis-store-spring-boot-starter</artifactId>
</dependency>
```

**知识库配置：**

```java
@Configuration
public class RagConfig {
    
    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel, 
                                   JedisPooled jedisPooled) {
        return RedisVectorStore.builder(jedisPooled, embeddingModel)
                .indexName("erp-knowledge")
                .prefix("erp:doc:")
                .build();
    }
    
    @Bean
    public QuestionAnswerAdvisor ragAdvisor(VectorStore vectorStore) {
        return new QuestionAnswerAdvisor(vectorStore, 
            SearchRequest.defaults().withTopK(5));
    }
}
```

**知识库内容（已有）：**

```
erp-ai/src/main/resources/knowledge/
├── faq/
│   ├── finance-faq.md      # 财务常见问题
│   ├── inventory-faq.md    # 库存常见问题
│   └── order-faq.md        # 订单常见问题
├── policies/
│   ├── discount-policy.md  # 折扣政策
│   └── return-policy.md    # 退货政策
├── products/
│   └── product-guide.md    # 产品指南
└── system/
    └── system-guide.md     # 系统使用指南
```

### 3.4 前端流式响应优化

**修改 `AIChatDrawer.vue`：**

```typescript
// 使用 SSE 流式响应
const sendMessageStream = async () => {
  if (!inputMessage.value.trim() || loading.value) return
  
  const userMsg = inputMessage.value
  inputMessage.value = ''
  messages.value.push({ role: 'user', content: userMsg })
  messages.value.push({ role: 'assistant', content: '' })
  
  loading.value = true
  const lastIndex = messages.value.length - 1
  
  try {
    const response = await fetch('/api/v1/ai/chat/stream', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: JSON.stringify({ 
        message: userMsg, 
        conversationId: currentChatId.value 
      })
    })
    
    const reader = response.body?.getReader()
    const decoder = new TextDecoder()
    
    while (true) {
      const { done, value } = await reader!.read()
      if (done) break
      
      const text = decoder.decode(value)
      messages.value[lastIndex].content += text
      scrollToBottom()
    }
  } catch (e) {
    messages.value[lastIndex].content = '连接服务失败，请重试。'
  } finally {
    loading.value = false
  }
}
```

**新增会话历史侧边栏：**

```vue
<template>
  <div class="chat-sidebar">
    <div class="sidebar-header">
      <el-button type="primary" @click="createNewChat">
        <el-icon><Plus /></el-icon> 新对话
      </el-button>
    </div>
    <div class="chat-list">
      <div v-for="chat in chatHistory" :key="chat.chatId"
           :class="['chat-item', { active: chat.chatId === currentChatId }]"
           @click="switchChat(chat.chatId)">
        <span class="chat-title">{{ chat.title }}</span>
        <el-dropdown @command="handleCommand($event, chat.chatId)">
          <el-icon><MoreFilled /></el-icon>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="rename">重命名</el-dropdown-item>
              <el-dropdown-item command="delete">删除</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
  </div>
</template>
```

---

## 四、数据库设计

### 4.1 会话历史表（可选，也可纯 Redis）

```sql
-- 如果需要持久化会话历史到 MySQL
CREATE TABLE ai_chat_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    chat_id VARCHAR(64) NOT NULL COMMENT '会话ID',
    title VARCHAR(200) COMMENT '会话标题',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_user_id (user_id),
    UNIQUE INDEX uk_chat_id (chat_id)
) COMMENT 'AI会话历史表';
```

---

## 五、API 接口设计

### 5.1 对话接口

| 方法 | 路径 | 描述 |
|------|------|------|
| POST | `/api/v1/ai/chat` | 普通对话 |
| POST | `/api/v1/ai/chat/stream` | 流式对话 |

### 5.2 会话历史接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/v1/ai/history` | 获取会话列表 |
| GET | `/api/v1/ai/history/{chatId}/messages` | 获取会话消息 |
| DELETE | `/api/v1/ai/history/{chatId}` | 删除会话 |
| PUT | `/api/v1/ai/history/{chatId}/title` | 重命名会话 |
| POST | `/api/v1/ai/history/new` | 创建新会话 |

### 5.3 知识库接口（管理员）

| 方法 | 路径 | 描述 |
|------|------|------|
| POST | `/api/v1/ai/knowledge/upload` | 上传知识文档 |
| GET | `/api/v1/ai/knowledge/list` | 知识文档列表 |
| DELETE | `/api/v1/ai/knowledge/{id}` | 删除知识文档 |

---

## 六、实施计划

### 第一阶段：核心功能完善（1-2天）

1. **工具函数集成**
   - 修改 `SpringAiConfig.java`，将 ErpTools 接入 ChatClient
   - 测试 Function Calling 功能

2. **流式响应优化**
   - 前端改用 SSE 实现流式输出
   - 添加打字机效果

### 第二阶段：会话管理（1天）

1. **后端**
   - 实现 `ChatHistoryRepository` 接口
   - 添加会话历史 Controller

2. **前端**
   - 添加会话历史侧边栏
   - 实现会话切换、删除、重命名

### 第三阶段：RAG知识库（2-3天）

1. **向量存储配置**
   - 选择向量数据库（Redis/PgVector）
   - 配置 VectorStore

2. **知识库管理**
   - 文档上传与向量化
   - RAG Advisor 集成

3. **知识库内容完善**
   - 整理 ERP 系统使用手册
   - 业务流程文档
   - 常见问题解答

### 第四阶段：高级功能（可选）

1. 多模态支持（图片识别）
2. 语音交互
3. 智能报表生成

---

## 七、配置说明

### 7.1 application.yml 配置

```yaml
# AI 功能配置
erp:
  ai:
    enabled: true
    # 知识库配置
    knowledge:
      enabled: true
      index-name: erp-knowledge
    # 对话配置
    chat:
      max-history: 20        # 最大历史消息数
      session-expire: 24     # 会话过期时间（小时）

spring:
  ai:
    openai:
      api-key: ${AI_API_KEY}
      base-url: ${AI_BASE_URL:https://api.openai.com}
      chat:
        options:
          model: gpt-4
          temperature: 0.7
```

### 7.2 环境变量

```bash
# 必需
AI_API_KEY=sk-xxx

# 可选（使用国内代理）
AI_BASE_URL=https://api.xty.app
```

---

## 八、测试用例

### 8.1 功能测试

| 测试场景 | 输入 | 预期输出 |
|----------|------|----------|
| 库存查询 | "查询苹果的库存" | 调用 queryStock，返回库存数据 |
| 库存预警 | "有哪些商品库存不足" | 调用 queryLowStockGoods |
| 应收查询 | "张三公司欠我们多少钱" | 调用 queryReceivable |
| 知识问答 | "如何创建采购订单" | RAG 检索系统指南 |
| 流式响应 | 任意问题 | 逐字输出，打字机效果 |

### 8.2 性能测试

- 单次对话响应时间 < 3s
- 流式首字响应时间 < 500ms
- 并发支持 > 50 用户

---

## 九、总结

本文档基于 `heima-ai` 项目的学习，结合 ERP 系统现有架构，规划了智能助手功能的完善方案。主要包括：

1. **工具函数集成** - 让 AI 能查询实时业务数据
2. **流式响应优化** - 提升用户体验
3. **会话历史管理** - 支持多轮对话和历史查看
4. **RAG知识库** - 基于向量检索的智能问答

建议按照实施计划分阶段推进，优先完成核心功能（工具函数+流式响应），再逐步完善会话管理和知识库功能。
