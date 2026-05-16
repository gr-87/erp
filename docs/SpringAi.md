## 一、业务需求阶段：
### <font style="color:rgb(26, 28, 30);">第一阶段：智能问答与业务导引（基于 RAG）</font>
**<font style="color:rgb(26, 28, 30);">目标：</font>**<font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(26, 28, 30);">让 AI 成为系统的“活手册”。</font>

+ **<font style="color:rgb(26, 28, 30);">实现方式：</font>**<font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(26, 28, 30);">将你的 ERP 操作文档、公司管理制度（如：采购审批流程、财务报销标准）上传到向量数据库（如 Redis Vector 或 Pinecone）。</font>
+ **<font style="color:rgb(26, 28, 30);">业务价值：</font>**
    - **<font style="color:rgb(26, 28, 30);">新员工入职：</font>**<font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(26, 28, 30);">员工问“怎么录入一笔新的零售订单？”，AI 自动提取文档步骤并回复：“1.进入零售管理模块；2.点击新增；3.扫描商品条码...”。</font>
    - **<font style="color:rgb(26, 28, 30);">政策咨询：</font>**<font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(26, 28, 30);">问“超过 5000 元的采购单需要谁审批？”，AI 根据内部制度回答：“需要部门经理和财务总监共同审批。”</font>

### <font style="color:rgb(26, 28, 30);">第二阶段：数据“开口说话”（基于 Function Calling）</font>
**<font style="color:rgb(26, 28, 30);">目标：</font>**<font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(26, 28, 30);">无需通过复杂报表，直接对话查数据。这是 ERP 系统中最惊艳的功能。</font>

+ **<font style="color:rgb(26, 28, 30);">实现方式：</font>**<font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(26, 28, 30);">利用 Spring AI 的</font><font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(15, 15, 16);">Function Calling</font><font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(26, 28, 30);">机制，将后端的 Service 方法暴露给 AI。</font>
+ **<font style="color:rgb(26, 28, 30);">业务场景：</font>**
    - **<font style="color:rgb(26, 28, 30);">库存即时查：</font>**
        * _<font style="color:rgb(26, 28, 30);">用户：</font>_<font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(26, 28, 30);">“库房里还有多少个 A 型轴承？”</font>
        * _<font style="color:rgb(26, 28, 30);">AI 执行逻辑：</font>_<font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(26, 28, 30);">识别意图 -> 调用</font><font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(15, 15, 16);">getStock(itemName="A型轴承")</font><font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(26, 28, 30);">-> 拿到数据库返回的数字 150 -> 回复：“目前 A 型轴承库存还有 150 个，存放于 1 号仓库。”</font>
    - **<font style="color:rgb(26, 28, 30);">销售日报：</font>**
        * _<font style="color:rgb(26, 28, 30);">用户：</font>_<font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(26, 28, 30);">“帮我统计下今天零售模块卖了多少钱？”</font>
        * _<font style="color:rgb(26, 28, 30);">AI 执行逻辑：</font>_<font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(26, 28, 30);">调用</font><font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(15, 15, 16);">getDailySalesReport()</font><font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(26, 28, 30);">-> 获取金额 -> 回复：“截止到目前，今日销售额共计 12,840 元，比昨天同期增长 15%。”</font>

### <font style="color:rgb(26, 28, 30);">第三阶段：自动化业务处理（指令执行）</font>
**<font style="color:rgb(26, 28, 30);">目标：</font>**<font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(26, 28, 30);">AI 不仅能看，还能帮用户做事。</font>

+ **<font style="color:rgb(26, 28, 30);">实现方式：</font>**<font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(26, 28, 30);">AI 解析用户指令，调用具有“写操作”权限的接口。</font>
+ **<font style="color:rgb(26, 28, 30);">业务场景：</font>**
    - **<font style="color:rgb(26, 28, 30);">草拟采购申请：</font>**
        * _<font style="color:rgb(26, 28, 30);">用户：</font>_<font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(26, 28, 30);">“帮我写一个向‘赛力斯供应商’购买 100 把扳手的采购申请。”</font>
        * _<font style="color:rgb(26, 28, 30);">AI 执行逻辑：</font>_<font style="color:rgb(26, 28, 30);"> </font><font style="color:rgb(26, 28, 30);">AI 提取出供应商、商品、数量，调用预置接口生成一条“待审核”状态的采购订单，并回复：“订单已生成草拟，请点击[这里]查看并提交审批。”</font>
    - **<font style="color:rgb(26, 28, 30);">异常提醒与跟进：</font>**
        * _<font style="color:rgb(26, 28, 30);">系统自动（AI推送）：</font>_<font style="color:rgb(26, 28, 30);"> “检测到商品‘润滑油’库存低于预警值 5，是否需要我联系首选供应商询价？”</font>

<font style="color:rgb(26, 28, 30);"></font>

<font style="color:rgb(26, 28, 30);"></font>

## <font style="color:rgb(26, 28, 30);">二、技术实现：</font>
利用Redis存储会话



在 ERP 系统中，Spring AI 与 Redis 的结合主要有三个核心场景：**向量数据库（RAG 知识库）**、**对话记忆（Chat Memory）** 以及 **响应缓存（Metadata Cache）**。

对于你的 ERP 系统，最实用的结合点是前两个。以下是详细的实现方案：

---

### 1. Redis 作为向量数据库 (实现智能知识库)
这是 Spring AI 最强大的地方。你可以把 ERP 的操作手册、公司规章制度存入 Redis。当用户提问时，AI 先去 Redis 里检索相关文档，再生成回答。

**前提条件：**  
你需要使用 **Redis Stack**（支持 Search 和 Vector 模块的 Redis 版本），标准的 Redis 不支持向量搜索。

#### A. 引入依赖
```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-redis-store-spring-boot-starter</artifactId>
</dependency>

```

#### B. 配置 Redis 向量存储
在 `application.yml` 中：

```yaml
spring:
  ai:
    vectorstore:
      redis:
        uri: redis://localhost:6379
        index: erp_knowledge_index
        prefix: "erp:"
```

#### C. 代码实现：将文档存入 Redis
```java
@Service
public class KnowledgeBaseService {
    @Autowired
    private VectorStore vectorStore;

    public void importDoc(String text) {
        // 1. 将文字拆解为文档片段
        List<Document> documents = List.of(new Document(text));
        // 2. 存入 Redis（Spring AI 会自动调用 Embedding 模型将文字转为向量）
        vectorStore.add(documents);
    }
}
```

---

### 2. Redis 作为对话记忆 (实现有上下文的聊天)
AI 本身是“健忘”的。如果你问“那 A 商品呢？”，它不知道“那”指的是什么。使用 Redis 存储对话上下文，AI 就能记住之前的聊天内容。

#### A. 实现逻辑
利用 Redis 的 `List` 或 `Hash` 结构存储用户的 Session ID 和对应的对话记录。

#### B. 代码示例
```java
@Service
public class ChatService {
    @Autowired
    private ChatClient chatClient;
    @Autowired
    private StringRedisTemplate redisTemplate;

    public String chat(String sessionId, String userMessage) {
        // 1. 从 Redis 获取历史记录（简单示例：取最近5条）
        String history = redisTemplate.opsForList().range("chat_history:" + sessionId, 0, 5).toString();

        // 2. 组合 Prompt
        String fullPrompt = "历史对话：" + history + "\n当前问题：" + userMessage;

        // 3. 调用 AI
        String assistantMessage = chatClient.call(fullPrompt);

        // 4. 将新对话存入 Redis 并设置过期时间（如30分钟）
        redisTemplate.opsForList().leftPush("chat_history:" + sessionId, "用户:" + userMessage);
        redisTemplate.opsForList().leftPush("chat_history:" + sessionId, "助手:" + assistantMessage);
        redisTemplate.expire("chat_history:" + sessionId, 30, TimeUnit.MINUTES);

        return assistantMessage;
    }
}
```

---

### 3. Redis 作为语义缓存 (节省 API 费用)
如果不同的用户反复问同一个问题（例如：“怎么改密码？”），你可以把 AI 的回复存入 Redis。

+ **传统缓存：** 只有输入完全一致（Key 匹配）才命中。
+ **语义缓存（Spring AI 高级特性）：** 只要输入的意思相近，就直接返回 Redis 里的结果，不调用昂贵的 LLM API。

---

### 4. 针对你 ERP 场景的架构图
1. **用户提问：** “最近 3 天销售额？”
2. **后端处理：**
    - **Step 1:** 检查 **Redis 缓存**，有没有最近生成的销售日报？有则直接返回。
    - **Step 2 (RAG):** 如果是问流程，去 **Redis Vector Store** 搜索相关文档片段。
    - **Step 3 (Memory):** 从 **Redis** 读取该用户的 `sessionId`，获取前几轮对话背景。
    - **Step 4 (Function Calling):** 如果需要查数据库，AI 触发函数调用 MySQL。
3. **结果返回：** AI 整合信息返回给前端，同时把这一轮对话存回 Redis。





## 三、本地知识库：
### 文档一：采购管理规范 (`procurement_v2.md`)
```markdown
# 采购管理标准作业程序 (SOP)

## 1. 供应商生命周期管理
### 1.1 供应商准入
- **基本资质**：必须具备营业执照、税务登记证。
- **初审流程**：由采购部进行实地考察，填写《供应商评估表》。
- **黑名单机制**：出现严重质量事故、延迟交付超过30天或存在商业贿赂行为的供应商，立即列入黑名单，3年内不得启用。

### 1.2 供应商等级划分
| 等级 | 评价指标 | 结算优惠 |
| :--- | :--- | :--- |
| A级 (核心) | 合格率 >98%, 交付及时率 >95% | 账期可延长15天，优先付款 |
| B级 (优选) | 合格率 90%-98% | 标准账期 |
| C级 (观察) | 合格率 <90% | 需提供整改报告，缩减采购份额 |

## 2. 采购执行逻辑
### 2.1 询价与定价
- **三方比价**：单笔采购金额 > 10,000元，必须提供至少3家独立供应商的报价单。
- **紧急采购**：因生产急需或库存断货发起的紧急采购，可由总监特批先行采购，24小时内补齐手续。

### 2.2 采购入库异常处理
- **数量差异**：实收数 < 应收数时，按实收录入，系统自动生成“补货单”或“欠货记录”；实收数 > 应收数时，超额部分需经采购员确认是否退回。
- **质量异常**：质检不合格，系统触发“退货流程”，由供应商在3个工作日内取回。
```

---

### 文档二：销售与客户管理规范 (`sales_v2.md`)
```markdown
# 销售管理与客户信用政策

## 1. 客户分级与定价策略
### 1.1 客户等级体系
1. **VIP客户**：年采购额 > 100万，享受系统底价 105% 的价格。
2. **普通批发商**：年采购额 20-100万，享受标准批发价。
3. **零售客户**：直接按系统建议零售价执行。

### 1.2 促销活动叠加规则
- **优先级**：单品折扣 > 满减活动 > 会员积分抵现。
- **限制**：特价清仓商品（标签包含"Clearance"）不参与任何形式的叠加优惠。

## 2. 信用额度与风控
- **自动锁定逻辑**：
    - 逾期未付款项 > 5,000元 且 超过15天。
    - 当前欠款总额超过授信额度的 120%。
- **解锁方式**：必须由财务录入回款单或由副总经理手动签发“临时放行条”。

## 3. 订单生命周期
- **草稿状态**：业务员录入，不占用库存。
- **已确认状态**：占用“逻辑库存”，等待财务审核。
- **待发货状态**：财务审核通过，锁定库存，通知仓库捡货。
```

---

### 文档三：仓库与零售作业指南 (`wms_retail_v2.md`)
```markdown
# 仓储与零售一体化操作指南

## 1. 多仓管理逻辑
- **逻辑分区**：
    - **正品仓**：可直接用于销售。
    - **待检仓**：新入库未质检，不参与可售库存统计。
    - **次品/维修仓**：仅限内部调拨。
- **库位管理**：采用“区-排-架-位”四级编码（如 A-01-03-12）。

## 2. 库存盘点逻辑
### 2.1 盘点频率
- **循环盘点**：针对高价值（A类）商品，每周进行一次抽盘。
- **全盘**：每季度末进行一次实物全盘，停工24小时。
### 2.2 盘点差异处理
- 差异率 < 0.3% 且金额 < 500元：仓管组长有权直接批准损益。
- 差异率 > 0.3% 或涉及贵重物品：必须由审计介入排查。

## 3. 零售 POS 端作业
- **离线模式**：网络断开时，POS 支持离线收银，数据缓存本地，联网后自动同步。
- **导购提成**：零售单据必须关联导购员ID，系统按“实付金额 - 运费 - 退款”计算佣金。
```

---

### 文档四：财务管理与内部控制 (`finance_v2.md`)
```markdown
# 财务核算与费用控制制度

## 1. 结算与对账
### 1.1 应收账款 (AR)
- **对账单生成**：每月25日，系统自动向客户发送本月电子对账单。
- **坏账准备**：账龄超过365天的应收账款，系统自动计提 50% 坏账准备。

### 1.2 应付账款 (AP)
- **三单匹配原则**：付款前必须匹配 **采购订单 (PO)**、**入库单 (GRN)** 和 **增值税发票**。三者信息（名称、单价、数量）不一致，财务有权拒绝付款。

## 2. 费用报销标准
| 项目 | 级别 | 标准 (每天) | 备注 |
| :--- | :--- | :--- | :--- |
| 差旅住宿 | 一线城市 | 500元 | 凭票实报实销 |
| 差旅住宿 | 二三线城市 | 300元 | 凭票实报实销 |
| 餐饮补贴 | 统一标准 | 80元 | 无需发票，按天发放 |
| 业务招待 | 经理级 | 500元/单 | 需关联销售线索ID |

## 3. 月度结账流程
- **结账截止日期**：每月最后一天 24:00。
- **前置条件**：所有仓库出入库单据必须审核完毕，所有 POS 离线数据必须同步完成。
```

---



给 Spring AI 开发者的进阶建议：

1. **利用 Markdown 的结构切分**：  
在使用 Spring AI 时，推荐使用 `MarkdownHeaderTextSplitter`（如果当前版本支持）或者自定义逻辑。这样，当 AI 检索到“## 2. 费用报销标准”下的内容时，它能清晰地知道这属于“财务管理”下的“费用控制”。
2. **增强 Metadata（元数据）**：  
在将这些 MD 文件存入 Redis 时，务必在 `Document` 的 metadata 中加入 `module` 标签：

```java
Document doc = new Document(content, Map.of("module", "finance", "type", "sop"));
```

这样用户问“财务怎么报销”时，你可以先过滤 `module = finance`，让搜索结果更精准。

3. **补充业务场景**：  
ERP 最难的是**异常处理**。你可以针对你自己的业务（比如你们是否涉及出口退税、是否涉及代加工），在 MD 文件中增加特殊的 `## 异常处理` 章节。























