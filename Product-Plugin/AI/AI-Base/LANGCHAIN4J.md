# LangChain4j 使用文档

本文档记录 AI-Base 模块中 LangChain4j 框架的集成方式、API 用法和扩展指南。

## 依赖信息

- **版本**: 1.9.1
- **模块**:
  - `dev.langchain4j:langchain4j` — 核心框架（AiServices 等）
  - `dev.langchain4j:langchain4j-open-ai` — OpenAI 兼容模型实现

声明位置：`gradle/libs.versions.toml` + `AI-Base/build.gradle`（以 `api` 方式导出，下游模块可直接使用）。

---

## 架构总览

```
┌─────────────────────────────────────────────────────┐
│  调用方（如 SummaryCodeAction）                       │
│    通过 Rapid 框架获取 LLMService                     │
│    调用 getStreamingModel() / getModel()             │
│    使用 StreamingChatResponseHandler 处理流式回复       │
└──────────────────────┬──────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────┐
│  LLMService 接口  (studio.ai.base.api)              │
│    → LLMServiceImpl 实现                             │
│    → 根据 LLMTaskType 查找对应的 LLMInfo 配置          │
│    → 构建 OpenAiStreamingChatModel / OpenAiChatModel │
└──────────────────────┬──────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────┐
│  HTTP 层                                             │
│    CustomOkHttpClientBuilder → OkHttpClientAdapter    │
│    基于 OkHttp 实现 LangChain4j 的 HttpClient 接口     │
│    支持同步请求 + SSE 流式响应                          │
└─────────────────────────────────────────────────────┘
```

---

## 核心类说明

### 1. LLMService — 模型获取入口

**路径**: `studio.ai.base.api.LLMService`

```java
public interface LLMService extends Service {
    // 获取流式模型（用于聊天、代码总结等需要逐 token 输出的场景）
    StreamingChatModel getStreamingModel(LLMTaskType llmTaskType);

    // 获取同步模型（用于一次性获取完整回复的场景）
    ChatModel getModel(LLMTaskType llmTaskType);

    // 通过 AiServices 创建声明式 AI 服务代理
    <T> T createService(Class<T> aiService, ChatModel chatLanguageModel);
    <T> T createService(Class<T> aiService, StreamingChatModel streamingChatLanguageModel);

    void reloadConfig();        // 重新加载模型配置
    boolean isAIConfigured();   // 检查 AI 是否已配置可用
}
```

**获取方式**（在 Rapid 框架内）：
```java
LLMService llmService = getService(AIBaseKeys.LLM_SERVICE);
```

### 2. LLMTaskType — 任务类型枚举

```java
public enum LLMTaskType {
    CHAT("chat", "聊天", "用于与用户直接交流，推荐使用较大的模型，尤其是推理模型"),
    SUPER("super", "复杂推理", "用于复杂场景任务的执行，推荐推理模型"),
    DEFAULT("default", "默认", "用于 Agent 相关的功能业务，推荐非推理模型，需要较快响应");
}
```

不同任务类型可在用户配置中绑定不同的模型，实现按场景分配模型。

### 3. LLMInfo — 模型配置数据

```kotlin
@Serializable
data class LLMInfo(
    val name: String,                       // 用户自定义 ID（不可重复）
    val modelName: String,                  // 模型名称（如 deepseek-r1, gpt-4o）
    val baseUrl: String,                    // API Base URL
    val apiKey: String,                     // API Key
    val returnThinking: Boolean = false,    // 是否返回推理思考内容
    val reasoningEffort: String = "",       // 思考长度: "minimal", "low", "medium", "high"
)
```

---

## 使用方式

### 方式一：流式聊天（推荐）

适用于需要逐 token 显示回复的场景（聊天、代码解释等）。

```kotlin
// 1. 获取流式模型
val model = getService(AIBaseKeys.LLM_SERVICE)
    .getStreamingModel(LLMTaskType.CHAT)

// 2. 发送消息，监听流式回调
model.chat("你的 prompt 内容", object : StreamingChatResponseHandler {

    override fun onPartialThinking(partialThinking: PartialThinking) {
        // 推理模型的思考过程（需模型配置 returnThinking = true）
        // partialThinking.text() 获取思考文本片段
    }

    override fun onPartialResponse(partialResponse: String) {
        // 正文内容的流式 token
    }

    override fun onCompleteResponse(completeResponse: ChatResponse) {
        // 流式传输完成
    }

    override fun onError(error: Throwable) {
        // 错误处理
    }
})
```

**需要导入**：
```kotlin
import dev.langchain4j.model.chat.response.ChatResponse
import dev.langchain4j.model.chat.response.PartialThinking
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler
```

### 方式二：同步聊天

适用于不需要流式输出、一次性获取完整回复的场景。

```kotlin
val model = getService(AIBaseKeys.LLM_SERVICE)
    .getModel(LLMTaskType.DEFAULT)

val response: ChatResponse = model.chat("你的 prompt 内容")
val text = response.aiMessage().text()
```

### 方式三：声明式 AI 服务（AiServices）

通过定义接口 + 注解，由 LangChain4j 自动代理实现。

```java
// 定义接口
public interface CodeExplainer {
    @SystemMessage("你是一个代码解释助手")
    @UserMessage("解释以下代码：{{code}}")
    String explain(@V("code") String code);
}

// 创建并使用
ChatModel model = getService(AIBaseKeys.LLM_SERVICE).getModel(LLMTaskType.DEFAULT);
CodeExplainer explainer = getService(AIBaseKeys.LLM_SERVICE).createService(CodeExplainer.class, model);
String explanation = explainer.explain(codeText);
```

**常用注解**（`dev.langchain4j.service` 包）：

| 注解 | 说明 |
|------|------|
| `@SystemMessage` | 系统提示词 |
| `@UserMessage` | 用户消息模板，支持 `{{var}}` 占位符 |
| `@V("name")` | 绑定模板变量 |

---

## 模型构建参数

`LLMServiceImpl.getStreamingModel()` 中的构建过程：

```kotlin
OpenAiStreamingChatModel.builder()
    .httpClientBuilder(CustomOkHttpClientBuilder())  // 自定义 OkHttp 客户端
    .apiKey(model.apiKey)
    .baseUrl(model.baseUrl)          // 支持 OpenAI 兼容 API（如 DeepSeek）
    .modelName(model.modelName)
    .temperature(1.0)
    .returnThinking(model.returnThinking)  // 启用推理内容返回
    .reasoningEffort("medium")             // 控制思考长度（可选）
    .build()
```

### Builder 常用参数一览

| 参数 | 类型 | 说明 |
|------|------|------|
| `apiKey` | String | API 密钥 |
| `baseUrl` | String | API 地址，兼容 OpenAI 格式的第三方服务 |
| `modelName` | String | 模型标识（如 `deepseek-r1`、`gpt-4o`） |
| `temperature` | Double | 温度参数，控制随机性（0.0 ~ 2.0） |
| `topP` | Double | 核采样参数 |
| `maxTokens` | Integer | 最大输出 token 数 |
| `returnThinking` | Boolean | 是否返回推理模型的思考过程 |
| `reasoningEffort` | String | 推理努力程度：`"minimal"` / `"low"` / `"medium"` / `"high"` |
| `httpClientBuilder` | HttpClientBuilder | 自定义 HTTP 客户端（本项目使用 OkHttp 适配） |

---

## HTTP 客户端适配

由于 LangChain4j 默认使用 JDK HttpClient，而 Android 环境不完整支持，本项目实现了 OkHttp 适配层：

| 类 | 说明 |
|---|------|
| `CustomOkHttpClientBuilder` | 实现 `HttpClientBuilder` 接口，配置连接/读取超时 |
| `OkHttpClientAdapter` | 实现 `HttpClient` 接口，处理同步请求和 SSE 流式响应 |

### 超时配置

```java
// CustomOkHttpClientBuilder 默认值
connectTimeout = Duration.ofSeconds(10);   // 连接超时 10s
readTimeout = Duration.ofSeconds(300);     // 读取超时 300s（流式响应需要较长时间）
```

### SSE 流式响应处理流程

`OkHttpClientAdapter.execute(request, parser, listener)` 内部：

```
1. 发起异步 HTTP 请求（call.enqueue）
2. 收到响应 → listener.onOpen()
3. 逐行读取响应流，解析 SSE 格式：
   - "event:" 行 → 事件名
   - "data:" 行  → 数据内容
   - 空行        → 一个事件结束，触发 listener.onEvent()
   - ":" 行      → 注释，忽略
4. 流结束 → listener.onClose()
5. 出错   → listener.onError()
```

---

## 与 AI 页面的集成

流式回复在 AI 聊天页面的完整数据流：

```
用户发送消息
    │
    ▼
controller.beginStreamResponse()
    → 添加 AssistantMessage(content="", thinkingContent="")
    → UI 显示"思考中..."呼吸动画
    │
    ▼  [推理 token 到达]
handler.onPartialThinking(PartialThinking)
    → controller.appendThinkingContent(token)
    → 推理区域展开，标题"正在深度思考..."
    │
    ▼  [正文 token 到达]
handler.onPartialResponse(String)
    → controller.appendStreamContent(token)
    → 隐藏思考指示器，流式渲染 Markdown
    │
    ▼  [传输完成]
handler.onCompleteResponse(ChatResponse)
    → controller.endStreamResponse()
    → 推理区域自动折叠，标题切换为"已深度思考"
```

### AIPageController 接口

```java
void beginStreamResponse();              // 开始流式响应
void appendThinkingContent(String token); // 追加推理思考内容
void appendStreamContent(String token);  // 追加正文内容
void endStreamResponse();                // 结束流式响应
```

---

## 完整使用示例

以下为一个典型的流式 AI 功能实现（参考 `SummaryCodeAction`）：

```kotlin
class MyAIAction : BaseDomainMenuAction() {

    override fun perform(arg: DataHolder) {
        thread {
            // 获取流式模型
            val model = getService(AIBaseKeys.LLM_SERVICE)
                .getStreamingModel(LLMTaskType.CHAT)

            runUI {
                // 获取 AI 页面控制器
                val page = getService(DomainServiceKeys.PAGE)
                    .findToolPage(AIPage.PAGE_ID) as? AIPage ?: return@runUI
                val controller = page.controller

                // 开始流式响应
                controller.beginStreamResponse()

                // 发送请求
                model.chat("你的 prompt", object : StreamingChatResponseHandler {
                    override fun onPartialThinking(partialThinking: PartialThinking) {
                        controller.appendThinkingContent(partialThinking.text())
                    }

                    override fun onPartialResponse(partialResponse: String) {
                        controller.appendStreamContent(partialResponse)
                    }

                    override fun onCompleteResponse(completeResponse: ChatResponse) {
                        controller.endStreamResponse()
                    }

                    override fun onError(error: Throwable) {
                        controller.endStreamResponse()
                        controller.appendStreamContent("\n错误: ${error.localizedMessage}")
                    }
                })
            }
        }
    }
}
```

---

## 注意事项

1. **线程安全**：`model.chat()` 的流式回调在 OkHttp 的后台线程中执行，`AIPageController` 的实现内部会 `post` 到 UI 线程
2. **OpenAI 兼容**：`baseUrl` 支持任何 OpenAI 格式兼容的 API 端点（DeepSeek、通义千问等）
3. **推理模型**：`returnThinking` 和 `reasoningEffort` 仅对支持推理的模型有效（如 DeepSeek-R1、o3 等），普通模型请保持关闭
4. **超时**：流式响应的读取超时为 300 秒，避免长时间推理被中断
