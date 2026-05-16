## **工作原理**

Function Calling 通过在应用程序和大模型之间的多步骤交互，使大模型可以参考外部工具信息进行回答。

1.  **发起第一次模型调用**
    
    应用程序首先向大模型发起一个包含用户问题与模型可调用工具清单的请求。
    
2.  **接收模型的工具调用指令（工具名称与入参）**
    
    若模型判断需要调用外部工具，会返回一个JSON格式的指令，用于告知应用程序需要执行的函数与入参。
    
    > 若模型判断无需调用工具，会返回自然语言格式的回复。
    
3.  **在应用端运行工具**
    
    应用程序接收到工具指令后，需要运行工具，获得工具输出结果。
    
4.  **发起第二次模型调用**
    
    获取到工具输出结果后，需添加至模型的上下文（messages），再次发起模型调用。
    
5.  **接收来自模型的最终响应**
    
    模型将工具输出结果和用户问题信息整合，生成自然语言格式的回复。
    

工作流程示意图如下所示：

![image](https://help-static-aliyun-doc.aliyuncs.com/assets/img/zh-CN/9952966771/CAEQYhiBgIDE9unxyRkiIDVjNDgwMDBjYTE0NzQ5MTBiMzBiNjJkNTk5ZjE2YTIz4358988_20240409160230.951.svg)

## **支持的模型**

千问

DeepSeek

GLM

Kimi

MiniMax

-   **文本生成模型**
    
    -   千问Max：Qwen3.6-Max系列、Qwen3-Max系列、Qwen-Max系列
        
    -   千问Plus：Qwen3.6-Plus系列、Qwen3.5-Plus系列、Qwen-Plus系列
        
    -   千问Flash：Qwen3.6-Flash系列、Qwen3.5-Flash系列、Qwen-Flash系列
        
    -   千问Coder：Qwen3-Coder系列、Qwen2.5-Coder系列、Qwen-Coder系列
        
    -   千问Turbo：Qwen-Turbo系列
        
    -   Qwen3.6开源系列
        
    -   Qwen3.5开源系列
        
    -   Qwen3开源系列
        
    -   Qwen2.5开源系列
        
-   **多模态模型**
    
    -   千问VL： Qwen3-VL-Plus系列、 Qwen3-VL-Flash系列
        
    -   千问Omni：Qwen3.5-Omni-Plus系列、Qwen3.5-Omni-Flash系列、Qwen3-Omni-Flash系列
        
    -   千问Omni-Realtime：Qwen3.5-Omni-Plus-Realtime系列、Qwen3.5-Omni-Flash-Realtime系列
        
    -   Qwen3-VL 开源系列
        

## **快速开始**

您需要已[获取API Key](https://help.aliyun.com/zh/model-studio/get-api-key)并[配置API Key到环境变量](https://help.aliyun.com/zh/model-studio/configure-api-key-through-environment-variables)。如果通过 OpenAI SDK 或 DashScope SDK 进行调用，需要[安装SDK](https://help.aliyun.com/zh/model-studio/install-sdk#210ee28162bs7)。

以天气查询场景为例，介绍快速使用 Function Calling 的方法。

OpenAI 兼容

DashScope

Python

Node.js

运行后得到如下输出：

```plaintext
正在调用工具 [get_current_weather]，参数：{'location': '北京'}
工具返回：北京今天是多云。
助手最终回复：北京今天是多云的天气。
```

## **如何使用**

Function Calling 支持两种传入工具信息的方式：

-   方式一：通过 tools 参数传入（推荐）
    
    请参见[如何使用](https://help.aliyun.com/zh/model-studio/qwen-function-calling#038e24005c1vt)，按照**定义工具**、**创建messages数组**、**发起 Function Calling**、**运行工具函数**、**大模型总结工具函数输出**的步骤进行调用。
    
-   方式二：通过 System Message 传入
    
    通过 tools 参数传入时，服务端会根据模型自动适配合适的 prompt 模板并组装，因此推荐您优先使用 tools 参数。 如果您在使用 Qwen 模型时不期望使用 tools 参数，请参见[通过 System Message 传入工具信息](https://help.aliyun.com/zh/model-studio/qwen-function-calling#afa52dfc56tqq)。
    

以下内容以 OpenAI 兼容调用方式为例，通过 tools 参数传入工具信息，向您分步骤介绍 Function Calling 的详细用法。

假设业务场景中会收到天气查询与时间查询两类问题。

### **1\. 定义工具**

工具是连接大模型与外部世界的桥梁，首先需要定义工具。

#### **1.1. 创建工具函数**

创建两个工具函数：天气查询工具与时间查询工具。

-   **天气查询工具**
    
    接收`arguments`参数，`arguments`格式为`{"location": "查询的地点"}`。工具的输出为字符串，格式为：`“{位置}今天是{天气}”`。
    
    > 为了便于演示，此处定义的天气查询工具并不真正查询天气，会从晴天、多云、雨天随机选择。在实际业务中可使用如[高德天气查询](https://lbs.amap.com/api/webservice/guide/api/weatherinfo)等工具进行替换。
    
-   **时间查询工具**
    
    时间查询工具不需要输入参数。工具的输出为字符串，格式为：`“当前时间：{查询到的时间}。”`。
    
    > 如果使用 Node.js，请运行`npm install date-fns`安装获取时间的工具包 date-fns：
    

Python

Node.js

运行工具后，得到输出：

```plaintext
测试工具输出：
上海今天是多云。
当前时间：2025-01-08 20:21:45。
```

#### **1.2 创建 tools 数组**

人类在选择工具之前，需要对工具有全面的了解，包括工具的功能、何时使用以及输入参数等。大模型也需要这些信息才能更准确地选择工具。请根据以下 JSON 格式提供工具信息。

|-   `type`字段固定为`"function"`；
|---|
    
-   `function`字段为 Object 类型；
    
    -   `name`字段为自定义的工具函数名称，建议使用与函数相同的名称，如`get_current_weather`或`get_current_time`；
        
    -   `description`字段是对工具函数功能的描述，大模型会参考该字段来选择是否使用该工具函数。
        
    -   `parameters`字段是对工具函数入参的描述，类型是 Object ，大模型会参考该字段来进行入参的提取。如果工具函数不需要输入参数，则无需指定`parameters`参数。
        
        -   `type`字段固定为`"object"`；
            
        -   `properties`字段描述了入参的名称、数据类型与描述，为 Object 类型，Key 值为入参的名称，Value 值为入参的数据类型与描述；
            
        -   `required`字段指定哪些参数为必填项，为 Array 类型。|对于天气查询工具来说，工具描述信息的格式如下：
```json
{
    "type": "function",
    "function": {
        "name": "get_current_weather",
        "description": "当你想查询指定城市的天气时非常有用。",
        "parameters": {
            "type": "object",
            "properties": {
                "location": {
                    "type": "string",
                    "description": "城市或县区，比如北京市、杭州市、余杭区等。"
                }
            },
            "required": ["location"]
        }
    }
}
```|

在发起 Function Calling 前，需在代码中定义工具信息数组（tools），包含每个工具的函数名、描述和参数定义。这个数组在后续发起Function Calling请求时作为参数传入。

Python

Node.js

### **2\. 创建messages数组**

Function Calling 通过 messages 数组向大模型传入指令与上下文信息。发起 Function Calling 前，messages 数组需要包含 System Message 与 User Message。

#### **System Message**

尽管在[创建 tools 数组](https://help.aliyun.com/zh/model-studio/qwen-function-calling#b7c8a0e72a9d0)时已经对工具的作用与何时使用工具进行了描述，但在 System Message 中强调何时调用工具通常会提高工具调用的准确率。在当前场景下，可以将 System Prompt 设置为：

```plaintext
你是一个很有帮助的助手。如果用户提问关于天气的问题，请调用 ‘get_current_weather’ 函数;
如果用户提问关于时间的问题，请调用‘get_current_time’函数。
请以友好的语气回答问题。
```

#### **User Message**

User Message 用于传入用户提问的问题。假设用户提问“上海天气”，此时的 messages 数组为：

Python

Node.js

> 由于备选工具包含天气查询与时间查询，也可提问关于当前时间的问题。

### **3\. 发起 Function Calling**

将创建好的 `tools` 与 `messages` 传入大模型，即可发起一次 Function Calling。大模型会判断是否调用工具。若调用，则返回该工具的函数名与参数。

> 支持的模型参见[支持的模型](https://help.aliyun.com/zh/model-studio/qwen-function-calling#48631a8d2emg8)。

Python

Node.js

由于用户提问为上海天气，大模型指定需要使用的工具函数名称为：`"get_current_weather"`，函数的入参为：`"{\"location\": \"上海\"}"`。

```json
{
    "content": "",
    "refusal": null,
    "role": "assistant",
    "audio": null,
    "function_call": null,
    "tool_calls": [
        {
            "id": "call_6596dafa2a6a46f7a217da",
            "function": {
                "arguments": "{\"location\": \"上海\"}",
                "name": "get_current_weather"
            },
            "type": "function",
            "index": 0
        }
    ]
}
```

需要注意，如果问题被大模型判断为无需使用工具，会通过`content`参数直接回复。在输入“你好”时，`tool_calls`参数为空，返回对象格式为：

```json
{
    "content": "你好！有什么可以帮助你的吗？如果你有关于天气或者时间的问题，我特别擅长回答。",
    "refusal": null,
    "role": "assistant",
    "audio": null,
    "function_call": null,
    "tool_calls": null
}
```

> 如果`tool_calls` 参数为空，可使程序直接返回 `content`，无需运行以下步骤。

> 若希望每次发起 Function Calling 后大模型都可以选择指定工具，请参见[强制工具调用](https://help.aliyun.com/zh/model-studio/qwen-function-calling#b0910669927j7)。

### **4\. 运行工具函数**

运行工具函数是将大模型的决策转化为实际操作的关键步骤。

> 运行工具函数的过程由您的计算环境而非大模型来完成。

由于大模型只可以输出字符串格式的内容，因此在运行工具函数前，需要对字符串格式的工具函数与入参分别解析。

-   工具函数
    
    建立一个**工具函数名称**到**工具函数实体**的映射`function_mapper`，将返回的工具函数字符串映射到工具函数实体；
    
-   入参
    
    Function Calling 返回的入参为 JSON 字符串，使用工具将其解析为 JSON 对象，提取入参信息。
    

完成解析后，将参数传入工具函数并执行，获取输出结果。

Python

Node.js

运行后得到如下输出：

```plaintext
上海今天是多云。
```

**说明**

在实际业务场景中，许多工具的核心功能是执行具体操作（如邮件发送、文件上传等），而非数据查询，这类工具执行后不会输出字符串。为帮助大模型了解工具运行状态，建议在设计此类工具时添加如“邮件发送完成”、"操作执行失败"等状态描述信息。

### **5\. 大模型总结工具函数输出**

工具函数的输出格式较为固定，如果直接返回给用户，可能会有语气生硬、不够灵活等问题。如果您希望大模型能够综合用户输入以及工具输出结果，生成自然语言风格的回复，可以将工具输出提交到模型上下文并再次向模型发出请求。

1.  添加 Assistant Message
    
    [发起 Function Calling](https://help.aliyun.com/zh/model-studio/qwen-function-calling#9f478b2e76wrk)后，通过`completion.choices[0].message`得到 Assistant Message，首先将它添加到 messages 数组中；
    
2.  添加 Tool Message
    
    将工具的输出通过`{"role": "tool", "content": "工具的输出","tool_call_id": completion.choices[0].message.tool_calls[0].id}`形式添加到 messages 数组。
    
    **说明**
    
    -   请确保工具的输出为字符串格式。
        
    -   `tool_call_id` 是系统为每一次的工具调用请求生成的**唯一标识符**。模型可能一次性要求调用多个工具，将多个工具结果返回给模型时，`tool_call_id`可确保工具的输出结果能够与它的调用意图对应。
        
    

Python

Node.js

此时的 messages 数组为：

```plaintext
[
  System Message -- 指引模型调用工具的策略
  User Message -- 用户的问题
  Assistant Message -- 模型返回的工具调用信息
  Tool Message -- 工具的输出信息（如果采用下文介绍的并行工具调用，可能有多个 Tool Message）
]
```

更新 messages 数组后，运行以下代码。

Python

Node.js

可从`content`得到回复内容：“上海今天的天气是多云。如果您有其他问题，欢迎继续提问。”

```json
{
    "content": "上海今天的天气是多云。如果您有其他问题，欢迎继续提问。",
    "refusal": null,
    "role": "assistant",
    "audio": null,
    "function_call": null,
    "tool_calls": null
}
```

至此，您已完成了一次完整的 Function Calling 流程。

## **进阶用法**

### **指定工具调用方式**

#### **并行工具调用**

单一城市的天气查询经过一次工具调用即可。如果输入问题需要调用多次工具，如“北京上海的天气如何”或“杭州天气，以及现在几点了”，[发起 Function Calling](https://help.aliyun.com/zh/model-studio/qwen-function-calling#9f478b2e76wrk) 后只会返回一个工具调用信息，以提问“北京上海的天气如何”为例：

```json
{
    "content": "",
    "refusal": null,
    "role": "assistant",
    "audio": null,
    "function_call": null,
    "tool_calls": [
        {
            "id": "call_61a2bbd82a8042289f1ff2",
            "function": {
                "arguments": "{\"location\": \"北京市\"}",
                "name": "get_current_weather"
            },
            "type": "function",
            "index": 0
        }
    ]
}
```

返回结果中只有北京市的入参信息。为了解决这一问题，在[发起 Function Calling](https://help.aliyun.com/zh/model-studio/qwen-function-calling#9f478b2e76wrk)时，可设置请求参数`parallel_tool_calls`为`true`，这样返回对象中将包含所有需要调用的工具函数与入参信息。

**说明**

并行工具调用适合任务之间无依赖的情况。若任务之间有依赖关系（工具A的输入与工具B的输出结果有关），请参见[快速开始](https://help.aliyun.com/zh/model-studio/qwen-function-calling#dd5a3dca390k9)，通过while循环实现串行工具调用（一次调用一个工具）。

Python

Node.js

在返回对象的`tool_calls`数组中包含了北京上海的入参信息：

```json
{
    "content": "",
    "role": "assistant",
    "tool_calls": [
        {
            "function": {
                "name": "get_current_weather",
                "arguments": "{\"location\": \"北京市\"}"
            },
            "index": 0,
            "id": "call_c2d8a3a24c4d4929b26ae2",
            "type": "function"
        },
        {
            "function": {
                "name": "get_current_weather",
                "arguments": "{\"location\": \"上海市\"}"
            },
            "index": 1,
            "id": "call_dc7f2f678f1944da9194cd",
            "type": "function"
        }
    ]
}
```

#### **强制工具调用**

大模型生成内容具有不确定性，有时会选择错误的工具进行调用。如果您希望对于某一类问题，大模型能够采取人为设定的策略（如强制使用某个工具、强制不使用工具），可修改`tool_choice`参数。`tool_choice`参数的默认值为`"auto"`，表示由大模型自主判断如何进行工具调用。

> 大模型总结工具函数输出时，请将`tool_choice`参数去除，否则 API 仍会返回工具调用信息。

-   **强制使用某个工具**
    
    如果您希望对于某一类问题，Function Calling 能强制调用某个工具，可设定`tool_choice`参数为`{"type": "function", "function": {"name": "the_function_to_call"}}`，大模型将不参与工具的选择，只输出入参信息。
    
    假设当前场景中只包含天气查询的问题，可修改 function\_calling 代码为：
    
    Python
    
    Node.js
    
    无论输入什么问题，返回对象的工具函数都会是`get_current_weather`。
    
    > 使用该策略前请确保问题与选择的工具相关，否则可能返回不符合预期的结果。
    
-   **强制不使用工具**
    
    如果您希望无论输入什么问题，Function Calling 都不会进行工具调用（返回对象中包含回复内容`content`而`tool_calls`参数为空），可设定`tool_choice`参数为`"none"`，或不传入`tools`参数，Function Calling 返回的`tool_calls`参数将始终为空。
    
    假设当前场景中的问题均无需调用工具，可修改 function\_calling 代码为：
    
    Python
    
    Node.js
    

### **多轮对话**

用户可能在第一轮提问“北京天气”，第二轮提问“上海的呢？”若模型上下文中没有第一轮的信息，模型无法判断需要调用哪个工具。建议在多轮对话场景中，每轮结束后维持 messages 数组，在此基础上添加 User Message并[发起 Function Calling](https://help.aliyun.com/zh/model-studio/qwen-function-calling#9f478b2e76wrk)以及后续步骤。messages 结构如下所示：

```plaintext
[
  System Message -- 指引模型调用工具的策略
  User Message -- 用户的问题
  Assistant Message -- 模型返回的工具调用信息
  Tool Message -- 工具的输出信息
  Assistant Message -- 模型总结的工具调用信息
  User Message -- 用户第二轮的问题
]
```

### **流式输出**

为了提升用户体验和减少等待时间，可使用流式输出实时获取工具函数名称与入参信息。其中：

-   工具调用的参数信息：以数据流的形式分块返回。
    
-   工具函数名称：在流式响应的第一个数据块中返回。
    

Python

Node.js

运行后得到如下输出：

```json
[ChoiceDeltaToolCall(index=0, id='call_8f08d2b0fc0c4d8fab7123', function=ChoiceDeltaToolCallFunction(arguments='{"location":', name='get_current_weather'), type='function')]
[ChoiceDeltaToolCall(index=0, id='', function=ChoiceDeltaToolCallFunction(arguments=' "杭州"}', name=None), type='function')]
None
```

运行以下代码拼接入参信息（`arguments`）：

Python

Node.js

获得如下输出：

```json
{"index":0,"id":"call_16c72bef988a4c6c8cc662","function":{"arguments":"{\"location\": \"杭州\"}","name":"get_current_weather"},"type":"function"}
```

在使用大模型总结工具函数输出步骤，添加的 Assistant Message 需要符合下方格式。仅需将下方的`tool_calls`中的元素替换为以上内容即可。

```json
{
    "content": "",
    "refusal": None,
    "role": "assistant",
    "audio": None,
    "function_call": None,
    "tool_calls": [
        {
            "id": "call_xxx",
            "function": {
                "arguments": '{"location": "xx"}',
                "name": "get_current_weather",
            },
            "type": "function",
            "index": 0,
        }
    ],
}
```

### **Responses API 的工具调用**

上述示例均基于 OpenAI Chat Completions 与DashScope API实现工具调用。若使用 OpenAI Responses API，工具调用的整体流程相同，但在接口格式上有以下区别：

|**维度**|**Chat Completions**|**Responses API**|
|---|---|---|
|工具定义格式|```json
{
    "type": "function",
    "function": {
        "name":...,
        "parameters":...
    }
}
```|```json
{
    "type": "function",
    "name":...,
    "parameters":...
}
```|
|工具调用输出|response.choices\[0\].message.tool\_calls|response.output 中 type 为 function\_call 的项|
|工具结果回传|```json
{
    "role": "tool",
    "tool_call_id":...,
    "content":...
}
```|```json
{
    "type": "function_call_output",
    "call_id":...,
    "output":...
}
```|
|最终回复|response.choices\[0\].message.content|response.output\_text|

Python

Node.js

### **全模态模型的工具调用**

全模态模型支持工具调用，包括 Qwen-Omni 系列和 Qwen-Omni-Realtime 系列，两者的调用方式不同。

#### Qwen-Omni 系列

Qwen3.5-Omni-Plus、Qwen3.5-Omni-Flash、Qwen3-Omni-Flash 系列支持工具调用，通过 OpenAI 兼容接口调用。在**获取工具信息阶段**，与其他模型有以下不同：

-   **必须使用流式输出：**千问Omni仅支持流式输出，在获取工具信息时也必须设置 `stream=True`。
    
-   **建议仅输出文本：**模型在获取工具信息（函数的名称和参数）时仅需文本信息，为避免生成不必要的音频，建议设置 `modalities=["text"]`。当输出包含文本和音频两种模态时，获取工具信息时需要跳过音频数据块。
    

> 千问Omni详情参见：[非实时（Qwen-Omni）](https://help.aliyun.com/zh/model-studio/qwen-omni)。

Python

Node.js

运行后得到如下输出：

```json
[ChoiceDeltaToolCall(index=0, id='call_391c8e5787bc4972a388aa', function=ChoiceDeltaToolCallFunction(arguments=None, name='get_current_weather'), type='function')]
[ChoiceDeltaToolCall(index=0, id='call_391c8e5787bc4972a388aa', function=ChoiceDeltaToolCallFunction(arguments=' {"location": "杭州市"}', name=None), type='function')]
None
```

拼接入参信息（`arguments`）的代码请参见[流式输出](https://help.aliyun.com/zh/model-studio/qwen-function-calling#ee24b4ca07c53)。

#### Qwen-Omni-Realtime 系列

Qwen3.5-Omni-Plus-Realtime、Qwen3.5-Omni-Flash-Realtime 系列支持工具调用，适用于语音对话场景。可通过 DashScope SDK 或 WebSocket 原生协议调用。

**工作流程**：

建立 WebSocket 连接后，通过 `session.update` 传入工具定义，即可进入以下交互流程：

**阶段一：语音输入与工具调用**

1.  用户发起语音提问，客户端采集音频并发送至服务端（对应 `append_audio()` 方法），服务端 VAD 检测语音结束后进行模型推理，判断需要调用工具。
    
2.  服务端将工具调用信息返回给客户端（对应 `response.function_call_arguments.done` 事件），包含函数名（`name`）、函数入参（`arguments`）和调用标识（`call_id`），示例如下：
    
    ```json
    {
        "type": "response.function_call_arguments.done",
        "response_id": "resp_JnTOsWXlFhKcFohZbtfz6",
        "item_id": "item_Rhcms7CauTNsQprV5S4Hr",
        "output_index": 0,
        "name": "get_current_weather",
        "call_id": "call_2be200f4cafe419b9530dd",
        "arguments": "{\"location\": \"杭州\"}"
    }
    ```
    
3.  客户端根据函数名和入参，在本地执行对应的工具函数，获得执行结果。
    

**阶段二：客户端回传工具结果并触发最终响应**

4.  客户端将工具执行结果发回服务端（对应 `conversation.item.create` 事件），包含调用标识（`call_id`）和执行结果（`output`），示例如下：
    
    ```json
    {
        "type": "conversation.item.create",
        "item": {
            "type": "function_call_output",
            "call_id": "call_2be200f4cafe419b9530dd",
            "output": "杭州今天天气为晴，气温25℃，微风"
        }
    }
    ```
    
5.  客户端继续发送 `response.create` 事件，触发服务端基于工具执行结果生成最终语音回答。
    
6.  客户端接收服务端返回的语音和文本（对应 `response.audio.delta` 和 `response.audio_transcript.delta` 事件），播放语音回复给用户。
    

> Qwen-Omni-Realtime 系列不支持 `tool_choice` 和 `parallel_tool_calls` 参数。

> 千问Omni-Realtime详情请参见：[实时（Qwen-Omni-Realtime）](https://help.aliyun.com/zh/model-studio/realtime)、[客户端事件](https://help.aliyun.com/zh/model-studio/client-events)、[服务端事件](https://help.aliyun.com/zh/model-studio/server-events)。

DashScope Python SDK

DashScope Java SDK

WebSocket(Python)

```python
# DashScope Python SDK v1.25.17
import os
import uuid
import threading
import traceback
import json
import base64
import signal
import sys
import time
from typing import Dict, Any, Optional, List
import pyaudio
import queue
import contextlib
import dashscope
from dashscope.audio.qwen_omni import *

# ==================== 常量定义 ====================
VOICE = 'Tina'
MODEL = "qwen3.5-omni-plus-realtime"
# 如果需要访问新加坡地域，请WS_URL将替换为：wss://dashscope-intl.aliyuncs.com/api-ws/v1/realtime
WS_URL = "wss://dashscope.aliyuncs.com/api-ws/v1/realtime"
# 配置 API Key，若没有设置环境变量，请用 API Key 将下行替换为 dashscope.api_key = "sk-xxx"
dashscope.api_key = os.getenv('DASHSCOPE_API_KEY')
AUDIO_SAMPLE_RATE = 16000
AUDIO_CHUNK_SIZE = 3200
OUTPUT_AUDIO_SAMPLE_RATE = 24000


# ==================== 工具定义 ====================
def get_train_price(src: str, dst: str) -> str:
    """查询火车票价格"""
    return f"{src}到{dst}的火车票价格为100~200元。"


def get_flight_price(src: str, dst: str) -> str:
    """查询飞机票价格"""
    return f"{src}到{dst}的机票价格为200~300美元。"


def get_current_weather(location: str) -> str:
    """查询指定城市天气"""
    return f"{location}今天天气为霾转晴，气温4/-4℃，微风"


# 统一的 OpenAI 格式工具定义
TOOLS = [
    {
        "type": "function",
        "function": {
            "name": "get_current_weather",
            "description": "当你想查询指定城市的天气时非常有用。",
            "parameters": {
                "type": "object",
                "properties": {
                    "location": {
                        "type": "string",
                        "description": "城市或县区，比如北京市、杭州市、余杭区等。",
                    }
                },
                "required": ["location"],
            },
        },
    },
    {
        "type": "function",
        "function": {
            "name": "get_flight_price",
            "description": "当你想查询飞机票价格时非常有用。",
            "parameters": {
                "type": "object",
                "properties": {
                    "src": {
                        "type": "string",
                        "description": "飞机起飞的城市，比如北京市、杭州市等。",
                    },
                    "dst": {
                        "type": "string",
                        "description": "飞机降落的城市，比如北京市、杭州市区等。",
                    },
                },
                "required": ["src", "dst"],
            },
        },
    },
    {
        "type": "function",
        "function": {
            "name": "get_train_price",
            "description": "当你想查询火车票价格时非常有用。",
            "parameters": {
                "type": "object",
                "properties": {
                    "src": {
                        "type": "string",
                        "description": "火车出发的城市，比如北京市、杭州市等。",
                    },
                    "dst": {
                        "type": "string",
                        "description": "火车到达的城市，比如北京市、杭州市区等。",
                    },
                },
                "required": ["src", "dst"],
            },
        },
    },
]

# 工具名称到函数的映射
TOOL_FUNCTIONS = {
    "get_current_weather": get_current_weather,
    "get_flight_price": get_flight_price,
    "get_train_price": get_train_price,
}


# ==================== 工具调用处理 ====================
def handle_tool_call(tool_call_response: Dict[str, Any]) -> Dict[str, Any]:
    """
    处理工具调用请求

    Args:
        tool_call_response: 包含 name, arguments, call_id 的工具调用信息

    Returns:
        更新后的工具调用响应，包含 output 字段
    """
    try:
        function_name = tool_call_response['name']
        tool_call_arguments = json.loads(tool_call_response['arguments'])

        print(f'[Tool Call] 开始处理: name={function_name}, args={tool_call_arguments}')

        # 查找对应的函数
        if function_name not in TOOL_FUNCTIONS:
            tool_call_response['output'] = f"客户端未找到工具: {function_name}"
            print(f'[Tool Call] 错误: 未找到工具 {function_name}')
            return tool_call_response

        # 调用函数
        func = TOOL_FUNCTIONS[function_name]
        result = func(**tool_call_arguments)
        tool_call_response['output'] = result

        print(f'[Tool Call] 完成: {result}')
        return tool_call_response

    except Exception as e:
        error_msg = f"工具调用失败: {str(e)}"
        tool_call_response['output'] = error_msg
        print(f'[Tool Call] 异常: {error_msg}')
        traceback.print_exc()
        return tool_call_response


def send_tool_call_response(conversation: OmniRealtimeConversation, response: Dict[str, Any]) -> None:
    """发送工具调用结果到服务端"""
    conversation.create_item({
        "id": 'item_' + uuid.uuid4().hex,
        "type": "function_call_output",
        "call_id": response['call_id'],
        "output": response["output"],
    })

# ==================== PCM 音频播放器 ====================
class PCMPlayer:
    """
    PCM 音频播放器

    使用双线程架构实现实时音频播放：
    - 解码线程：将 base64 编码的音频数据解码为原始 PCM 数据
    - 播放线程：将 PCM 数据写入音频输出设备

    支持动态添加音频数据、取消播放、保存音频文件等功能。
    """

    def __init__(self, pya: pyaudio.PyAudio, sample_rate=24000, chunk_size_ms=100, save_file=False):
        """
        初始化 PCM 播放器

        Args:
            pya: pyaudio.PyAudio 实例
            sample_rate: 音频采样率（Hz），默认 24000
            chunk_size_ms: 音频块大小（毫秒），影响取消播放的延迟，默认 100ms
            save_file: 是否保存播放的音频到文件（result.pcm），默认 False
        """

        self.pya = pya
        self.sample_rate = sample_rate
        self.chunk_size_bytes = chunk_size_ms * sample_rate * 2 // 1000
        self.player_stream = pya.open(format=pyaudio.paInt16,
                                       channels=1,
                                       rate=sample_rate,
                                       output=True)

        self.raw_audio_buffer: queue.Queue = queue.Queue()
        self.b64_audio_buffer: queue.Queue = queue.Queue()
        self.status_lock = threading.Lock()
        self.status = 'playing'
        self.decoder_thread = threading.Thread(target=self.decoder_loop)
        self.player_thread = threading.Thread(target=self.player_loop)
        self.decoder_thread.start()
        self.player_thread.start()
        self.complete_event: threading.Event = None
        self.save_file = save_file
        if self.save_file:
            self.out_file = open('result.pcm', 'wb')

    def decoder_loop(self):
        """解码线程：将 base64 音频数据解码为 PCM 原始数据"""
        while self.status != 'stop':
            recv_audio_b64 = None
            with contextlib.suppress(queue.Empty):
                recv_audio_b64 = self.b64_audio_buffer.get(timeout=0.1)
            if recv_audio_b64 is None:
                continue
            recv_audio_raw = base64.b64decode(recv_audio_b64)
            # push raw audio data into queue by chunk
            for i in range(0, len(recv_audio_raw), self.chunk_size_bytes):
                chunk = recv_audio_raw[i:i + self.chunk_size_bytes]
                self.raw_audio_buffer.put(chunk)
                if self.save_file:
                    self.out_file.write(chunk)

    def player_loop(self):
        """播放线程：将 PCM 数据写入音频输出设备"""
        while self.status != 'stop':
            recv_audio_raw = None
            with contextlib.suppress(queue.Empty):
                recv_audio_raw = self.raw_audio_buffer.get(timeout=0.1)
            if recv_audio_raw is None:
                if self.complete_event:
                    self.complete_event.set()
                continue
            # write chunk to pyaudio audio player, wait until finish playing this chunk.
            self.player_stream.write(recv_audio_raw)

    def cancel_playing(self):
        """取消播放：清空所有缓冲队列"""
        self.b64_audio_buffer.queue.clear()
        self.raw_audio_buffer.queue.clear()

    def add_data(self, data):
        """添加 base64 编码的音频数据到播放队列"""
        self.b64_audio_buffer.put(data)

    def wait_for_complete(self):
        """等待播放完成"""
        self.complete_event = threading.Event()
        self.complete_event.wait()
        self.complete_event = None

    def shutdown(self):
        """关闭播放器并释放资源"""
        self.status = 'stop'
        self.decoder_thread.join()
        self.player_thread.join()
        self.player_stream.close()
        if self.save_file:
            self.out_file.close()

# ==================== 音频管理器 ====================
class AudioManager:
    """管理音频输入输出资源"""

    def __init__(self):
        self.pya: Optional[pyaudio.PyAudio] = None
        self.mic_stream: Optional[pyaudio.Stream] = None
        self.player: Optional[PCMPlayer] = None

    def initialize(self) -> None:
        """初始化音频设备"""
        print('初始化音频设备...')
        self.pya = pyaudio.PyAudio()
        self.mic_stream = self.pya.open(
            format=pyaudio.paInt16,
            channels=1,
            rate=AUDIO_SAMPLE_RATE,
            input=True
        )
        self.player = PCMPlayer(self.pya, sample_rate=OUTPUT_AUDIO_SAMPLE_RATE)
        print('音频设备初始化完成')

    def read_audio_chunk(self) -> Optional[bytes]:
        """读取音频数据块"""
        if not self.mic_stream:
            return None
        try:
            return self.mic_stream.read(AUDIO_CHUNK_SIZE, exception_on_overflow=False)
        except Exception as e:
            print(f'[Error] 读取音频数据失败: {e}')
            return None

    def cleanup(self) -> None:
        """清理音频资源"""
        print('清理音频资源...')
        if self.player:
            self.player.shutdown()
        if self.mic_stream:
            self.mic_stream.close()
        if self.pya:
            self.pya.terminate()
        print('音频资源清理完成')


# ==================== 回调处理器 ====================
class OmniCallback(OmniRealtimeCallback):
    """Omni 实时对话回调处理器"""

    def __init__(self, audio_manager: AudioManager):
        self.audio_manager = audio_manager
        self.tool_calls: Dict[str, Dict[str, Any]] = {}
        self.all_response_text: str = ''
        self.last_package_time: float = 0
        self.is_first_text: bool = True
        self.is_first_audio: bool = True
        self.conversation: Optional[OmniRealtimeConversation] = None

    def set_conversation(self, conversation: OmniRealtimeConversation) -> None:
        """设置对话实例引用"""
        self.conversation = conversation

    def on_open(self) -> None:
        """连接建立时的回调"""
        print('连接已建立')
        self.audio_manager.initialize()
        self.last_package_time = time.time() * 1000
        self.is_first_text = True
        self.is_first_audio = True
        self.tool_calls = {}
        self.all_response_text = ''

    def on_close(self, close_status_code: int, close_msg: str) -> None:
        """连接关闭时的回调"""
        print(f'连接已关闭: code={close_status_code}, msg={close_msg}')
        self.audio_manager.cleanup()
        sys.exit(0)

    def on_event(self, response: Dict[str, Any]) -> None:
        """处理事件回调"""
        try:
            event_type = response.get('type', '')

            # 会话创建
            if event_type == 'session.created':
                print(f'会话已启动: {response["session"]["id"]}')

            # 语音转文本完成
            elif event_type == 'conversation.item.input_audio_transcription.completed':
                print(f'用户问题: {response.get("transcript", "")}')

            # 文本增量响应
            elif event_type in ('response.audio_transcript.delta', 'response.text.delta'):
                if self.is_first_text:
                    self.is_first_text = False
                    latency = time.time() * 1000 - self.last_package_time
                    print(f'首字延迟 (VAD结束): {latency:.0f} ms')

                text = response.get('delta', '')
                self.all_response_text += text

            # 音频增量响应
            elif event_type == 'response.audio.delta':
                if self.is_first_audio:
                    self.is_first_audio = False
                    latency = time.time() * 1000 - self.last_package_time
                    print(f'首音延迟 (VAD结束): {latency:.0f} ms')

                audio_interval = time.time() * 1000 - self.last_package_time
                print(f'音频间隔: {audio_interval:.0f} ms')
                self.last_package_time = time.time() * 1000

                recv_audio_b64 = response.get('delta', '')
                if self.audio_manager.player:
                    self.audio_manager.player.add_data(recv_audio_b64)

            # VAD 检测到语音开始
            elif event_type == 'input_audio_buffer.speech_started':
                print('====== VAD 检测到语音开始 ======')
                if self.audio_manager.player:
                    self.audio_manager.player.cancel_playing()

            # VAD 检测到语音结束
            elif event_type == 'input_audio_buffer.speech_stopped':
                print('====== VAD 检测到语音结束 ======')
                self.last_package_time = time.time() * 1000
                self.is_first_text = True
                self.is_first_audio = True
                self.tool_calls = {}

            # 函数调用参数完成
            elif event_type == 'response.function_call_arguments.done':
                print('====== 收到工具调用请求 ======')
                call_id = response.get('call_id', '')
                self.tool_calls[call_id] = response.copy()
                self.tool_calls[call_id]['processed'] = False

            # 响应完成
            elif event_type == 'response.done':
                print('====== 响应完成 ======')
                print(f'完整回复: {self.all_response_text}')

                if self.conversation:
                    response_id = self.conversation.get_last_response_id()
                    text_delay = self.conversation.get_last_first_text_delay()
                    audio_delay = self.conversation.get_last_first_audio_delay()

                    # 只有当所有指标都可用时才打印详细指标
                    if response_id is not None and text_delay is not None and audio_delay is not None:
                        print(f'[Metric] 响应ID: {response_id}, '
                              f'首字延迟: {text_delay:.0f}ms, '
                              f'首音延迟: {audio_delay:.0f}ms')
                    else:
                        print('[Metric] 指标信息暂不可用（可能是工具调用后的响应）')

                self.all_response_text = ''

        except Exception as e:
            print(f'[Error] 处理事件异常: {e}')
            traceback.print_exc()

    def process_pending_tool_calls(self) -> bool:
        """
        处理待处理的工具调用

        Returns:
            是否有新的工具调用需要响应
        """
        has_pending = False

        for call_id, tool_call in self.tool_calls.items():
            if not tool_call.get('processed', False):
                has_pending = True
                tool_call['processed'] = True

                # 处理工具调用
                result = handle_tool_call(tool_call)

                # 发送结果到服务端
                if self.conversation:
                    send_tool_call_response(self.conversation, result)

        return has_pending


# ==================== 主程序 ====================
def main():
    """主函数"""
    print('正在初始化 Omni 实时对话...')

    # 创建音频管理器
    audio_manager = AudioManager()

    # 创建回调处理器
    callback = OmniCallback(audio_manager)

    # 创建对话实例
    conversation = OmniRealtimeConversation(
        api_key=dashscope.api_key,
        url=WS_URL,
        model=MODEL,
        callback=callback,
    )

    # 设置回调中的对话引用
    callback.set_conversation(conversation)

    # 建立连接
    conversation.connect()

    # 配置会话参数
    omni_output_modalities = [MultiModality.AUDIO, MultiModality.TEXT]

    conversation.update_session(
        output_modalities=omni_output_modalities,
        voice=VOICE,
        input_audio_format=AudioFormat.PCM_16000HZ_MONO_16BIT,
        output_audio_format=AudioFormat.PCM_24000HZ_MONO_16BIT,
        enable_input_audio_transcription=True,
        enable_turn_detection=True,
        turn_detection_type='server_vad',
        tools=TOOLS,
    )

    # 设置信号处理
    def signal_handler(sig, frame):
        print('\n接收到 Ctrl+C，正在停止...')
        conversation.close()
        audio_manager.cleanup()
        print('Omni 实时对话已停止')
        sys.exit(0)

    signal.signal(signal.SIGINT, signal_handler)
    print("按 Ctrl+C 停止对话...\n")

    # 主循环：持续发送音频并检查工具调用
    try:
        while True:
            # 处理待处理的工具调用
            has_tool_calls = callback.process_pending_tool_calls()

            if has_tool_calls:
                print("*** 工具调用完成，创建新响应 ***")
                conversation.create_response(
                    instructions=None,
                    output_modalities=omni_output_modalities
                )
                print('====== 工具调用处理完成 ======\n')

            # 读取并发送音频数据
            audio_data = audio_manager.read_audio_chunk()
            if audio_data:
                audio_b64 = base64.b64encode(audio_data).decode('ascii')
                conversation.append_audio(audio_b64)
            else:
                break

    except KeyboardInterrupt:
        signal_handler(signal.SIGINT, None)
    except Exception as e:
        print(f'[Error] 主循环异常: {e}')
        traceback.print_exc()
    finally:
        conversation.close()
        audio_manager.cleanup()


if __name__ == '__main__':
    main()
```

### **深度思考模型的工具调用**

深度思考模型在输出工具调用信息前会进行思考，可以提升决策的可解释性与可靠性。

1.  **思考过程**
    
    模型逐步分析用户意图、识别所需工具、验证参数合法性，并规划调用策略；
    
2.  **工具调用**
    
    模型以结构化格式输出一个或多个函数调用请求。
    
    > 支持并行工具调用。
    

以下展示流式调用深度思考模型的工具调用示例。

> 文本生成思考模型请参见：[深度思考](https://help.aliyun.com/zh/model-studio/deep-thinking)；多模态思考模型请参见：[图像与视频理解](https://help.aliyun.com/zh/model-studio/vision)、[非实时（Qwen-Omni）](https://help.aliyun.com/zh/model-studio/qwen-omni)。

> `tool_choice`参数只支持设置为`"auto"`（默认值，表示由模型自主选择工具）或`"none"`（强制模型不选择工具）。

OpenAI兼容

DashScope

Python

Node.js

HTTP

### **示例代码**

```python
import os
from openai import OpenAI

# 初始化OpenAI客户端，配置阿里云DashScope服务
client = OpenAI(
    # 若没有配置环境变量，请用阿里云百炼API Key将下行替换为：api_key="sk-xxx",
    # 各地域的API Key不同。获取API Key：https://help.aliyun.com/zh/model-studio/get-api-key
    api_key=os.getenv("DASHSCOPE_API_KEY"),  # 从环境变量读取API密钥
    # 以下是北京地域base_url，如果使用新加坡地域的模型，需要将base_url替换为：https://dashscope-intl.aliyuncs.com/compatible-mode/v1
    base_url="https://dashscope.aliyuncs.com/compatible-mode/v1",
)

# 定义可用工具列表
tools = [
    # 工具1 获取当前时刻的时间
    {
        "type": "function",
        "function": {
            "name": "get_current_time",
            "description": "当你想知道现在的时间时非常有用。",
            "parameters": {}  # 无需参数
        }
    },  
    # 工具2 获取指定城市的天气
    {
        "type": "function",
        "function": {
            "name": "get_current_weather",
            "description": "当你想查询指定城市的天气时非常有用。",
            "parameters": {  
                "type": "object",
                "properties": {
                    "location": {
                        "type": "string",
                        "description": "城市或县区，比如北京市、杭州市、余杭区等。"
                    }
                },
                "required": ["location"]  # 必填参数
            }
        }
    }
]

messages = [{"role": "user", "content": input("请输入问题：")}]

# 多模态模型的 message示例
# messages = [{
#     "role": "user",
#     "content": [
#              {"type": "image_url","image_url": {"url": "https://img.alicdn.com/imgextra/i4/O1CN014CJhzi20NOzo7atOC_!!6000000006837-2-tps-2048-1365.png"}},
#              {"type": "text", "text": "根据图像上的地点，请问该地点当前的天气"}]
#     }]

completion = client.chat.completions.create(
    # 此处以qwen3.6-plus为例，可更换为其它深度思考模型
    model="qwen3.6-plus",
    messages=messages,
    extra_body={
        # 开启深度思考
        "enable_thinking": True
    },
    tools=tools,
    parallel_tool_calls=True,
    stream=True,
    # 解除注释后，可以获取到token消耗信息
    # stream_options={
    #     "include_usage": True
    # }
)

reasoning_content = ""  # 定义完整思考过程
answer_content = ""     # 定义完整回复
tool_info = []          # 存储工具调用信息
is_answering = False   # 判断是否结束思考过程并开始回复
print("="*20+"思考过程"+"="*20)
for chunk in completion:
    if not chunk.choices:
        # 处理用量统计信息
        print("\n"+"="*20+"Usage"+"="*20)
        print(chunk.usage)
    else:
        delta = chunk.choices[0].delta
        # 处理AI的思考过程（链式推理）
        if hasattr(delta, 'reasoning_content') and delta.reasoning_content is not None:
            reasoning_content += delta.reasoning_content
            print(delta.reasoning_content,end="",flush=True)  # 实时输出思考过程
            
        # 处理最终回复内容
        else:
            if not is_answering:  # 首次进入回复阶段时打印标题
                is_answering = True
                print("\n"+"="*20+"回复内容"+"="*20)
            if delta.content is not None:
                answer_content += delta.content
                print(delta.content,end="",flush=True)  # 流式输出回复内容
            
            # 处理工具调用信息（支持并行工具调用）
            if delta.tool_calls is not None:
                for tool_call in delta.tool_calls:
                    index = tool_call.index  # 工具调用索引，用于并行调用
                    
                    # 动态扩展工具信息存储列表
                    while len(tool_info) <= index:
                        tool_info.append({})
                    
                    # 收集工具调用ID（用于后续函数调用）
                    if tool_call.id:
                        tool_info[index]['id'] = tool_info[index].get('id', '') + tool_call.id
                    
                    # 收集函数名称（用于后续路由到具体函数）
                    if tool_call.function and tool_call.function.name:
                        tool_info[index]['name'] = tool_info[index].get('name', '') + tool_call.function.name
                    
                    # 收集函数参数（JSON字符串格式，需要后续解析）
                    if tool_call.function and tool_call.function.arguments:
                        tool_info[index]['arguments'] = tool_info[index].get('arguments', '') + tool_call.function.arguments
            
print(f"\n"+"="*19+"工具调用信息"+"="*19)
if not tool_info:
    print("没有工具调用")
else:
    print(tool_info)
```

### **返回结果**

输入“四个直辖市的天气”，得到以下返回结果：

```plaintext
====================思考过程====================
好的，用户问的是“四个直辖市的天气”。首先，我需要明确四个直辖市是哪几个。根据中国的行政区划，直辖市包括北京、上海、天津和重庆。所以用户想知道这四个城市的天气情况。

接下来，我需要检查可用的工具。提供的工具中有get_current_weather函数，参数是location，类型字符串。每个城市需要单独查询，因为函数一次只能查一个地点。因此，我需要为每个直辖市调用一次这个函数。

然后，我需要考虑如何生成正确的工具调用。每个调用应该包含城市名称作为参数。比如，第一个调用是北京，第二个是上海，依此类推。确保参数名称是location，值是正确的城市名。

另外，用户可能希望得到每个城市的天气信息，所以需要确保每个函数调用都正确无误。可能需要连续调用四次，每次对应一个城市。不过，根据工具的使用规则，可能需要分多次处理，或者一次生成多个调用。但根据示例，可能每次只调用一个函数，所以可能需要逐步进行。

最后，确认是否有其他需要考虑的因素，比如参数是否正确，城市名称是否准确，以及是否需要处理可能的错误情况，比如城市不存在或API不可用。但目前看来，四个直辖市都是明确的，应该没问题。
====================回复内容====================

===================工具调用信息===================
[{'id': 'call_767af2834c12488a8fe6e3', 'name': 'get_current_weather', 'arguments': '{"location": "北京市"}'}, {'id': 'call_2cb05a349c89437a947ada', 'name': 'get_current_weather', 'arguments': '{"location": "上海市"}'}, {'id': 'call_988dd180b2ca4b0a864ea7', 'name': 'get_current_weather', 'arguments': '{"location": "天津市"}'}, {'id': 'call_4e98c57ea96a40dba26d12', 'name': 'get_current_weather', 'arguments': '{"location": "重庆市"}'}]
```

## **应用于生产环境**

### **测试工具调用准确率**

-   **建立评估体系**：
    
    构建贴近真实业务的测试数据集，并定义清晰的评估指标，如：工具选择准确率、参数提取准确率、端到端成功率等。
    
-   **优化提示词**
    
    根据测试暴露出的具体问题（选错工具、参数错误），针对性地优化系统提示词、工具描述和参数描述，是核心的调优手段。
    
-   **升级模型**
    
    当提示词工程调优无法提升性能时，升级到能力更强的模型版本（如 `qwen3.6-plus`）是提升指标最直接有效的方法。
    

### **动态控制工具数量**

当应用集成的工具数量超过几十甚至上百个时，将整个工具库全部提供给模型会带来以下问题：

-   **性能下降**：模型在庞大的工具集中选择正确工具的难度剧增；
    
-   **成本与延迟**：大量的工具描述会消耗巨量的输入 Token，导致费用上升和响应变慢；
    

解决方案是**在调用模型前，增加一个工具路由/检索层**，根据用户当前查询，从完整的工具库中快速、精准地筛选出一个小而相关的工具子集，再将其提供给模型。

**实现工具路由的几种主流方法：**

-   **语义检索**
    
    预先将所有工具的描述信息（`description`）通过 Embedding 模型转化为向量，并存入向量数据库。当用户查询时，将查询向量通过向量相似度搜索，召回最相关的 Top-K 个工具。
    
-   **混合检索**
    
    将语义检索的“模糊匹配”能力与传统关键词或元数据标签的“精确匹配”能力相结合。为工具添加 `tags` 或 `keywords` 字段，检索时同时进行向量搜索和关键词过滤，可以大幅提升高频或特定场景下的召回精准度。
    
-   **轻量级 LLM 路由器**
    
    对于更复杂的路由逻辑，可以使用一个更小、更快、更便宜的模型（如 Qwen-Flash）作为前置“路由模型”。它的任务是根据用户问题输出相关的工具名称列表。
    

**实践建议**

-   **保持候选集精简**：无论使用何种方法，最终提供给主模型的工具数量建议**不超过 20 个**。这是在模型认知负荷、成本、延迟和准确率之间的最佳平衡点。
    
-   **分层过滤策略**：可以构建一个漏斗式的路由策略。例如，先用成本极低的关键词/规则匹配进行第一轮筛选，过滤掉明显不相关的工具，再对剩余的工具进行语义检索，从而提高效率和质量。
    

### **工具安全性原则**

将工具执行能力开放给大模型时，必须将安全置于首位。核心原则是“最小权限”和“人类确认”。

-   **最小权限原则**：为模型提供的工具集应严格遵守最小权限原则。默认情况下，工具应是只读的（如查询天气、搜索文档），避免直接提供任何涉及状态变更或资源操作的“写”权限。
    
-   **危险工具隔离**：请勿向大模型直接提供危险工具，例如执行任意代码（`code interpreter`）、操作文件系统（`fs.delete`）、执行数据库删除或更新操作（`db.drop_table`）或涉及资金流转的工具（`payment.transfer`）。
    
-   **人类参与**：对于所有高权限或不可逆的操作，必须引入人工审核和确认环节。模型可以生成操作请求，但最终的执行“按钮”必须由人类用户点击。例如，模型可以准备好一封邮件，但发送操作需要用户确认。
    

### **用户体验优化**

Function Calling 链路较长，任何一个环节出问题都可能导致用户体验下降。

#### **处理工具运行失败**

工具运行失败是常见情况。可采取以下策略：

-   **最大重试次数**：设置合理的重试上限（例如 3 次），避免因连续失败导致用户长时间等待或系统资源浪费。
    
-   **提供兜底话术**：当重试耗尽或遇到无法解决的错误时，应向用户返回清晰、友好的提示信息，例如：“抱歉，我暂时无法查询到相关信息，可能是服务有些繁忙，请您稍后再试。”
    

#### **应对处理延迟**

较高的延迟会降低用户满意度，需要通过前端交互和后端优化来改善。

-   **设置超时时间**：为 Function Calling 的每一步设置独立且合理的超时时间。一旦超时，应立即中断操作并给出反馈。
    
-   **提供即时反馈**：开始执行 Function Calling 时，建议在界面上给出提示，如“正在为您查询天气...”、“正在搜索相关信息...”，向用户实时反馈处理进度。
    

## **计费说明**

除了 messages 数组中的 Token 外，工具描述信息也会作为输入 Token 拼接到提示词中进行计费。

## **通过 System Message 传入工具信息**

## 错误码

如果模型调用失败并返回报错信息，请参见[错误信息](https://help.aliyun.com/zh/model-studio/error-code)进行解决。