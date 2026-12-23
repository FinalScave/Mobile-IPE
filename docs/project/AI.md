# AI 模块

## 1. 模块定位

仓库中的 AI 能力主要位于 `Product-Plugin/AI`，当前可以分成两个核心模块：

- `AI-Base`
- `Android-Assistant`

这两层的职责不同：

- `AI-Base` 负责 AI 基础设施
- `Android-Assistant` 负责把 AI 真正接到 IDE 和工程上下文里

因此不要把 AI 理解成一个单独页面。  
它本质上是一套：

- 页面
- 服务
- Agent 执行器
- 工具注册体系

共同组成的插件能力。

## 2. 模块分工

### 2.1 `AI-Base`

`AI-Base` 是通用 AI 底座，主要负责：

- 注册 AI 页面入口
- 注册 AI 设置项
- 注册 `LLMService`
- 注册 `AIPageService`
- 注册 `AgentService`
- 提供聊天页面的数据模型与控制器接口
- 提供 Agent 执行与工具调度框架

对应的插件入口是 `AIPluginApplication`。

### 2.2 `Android-Assistant`

`Android-Assistant` 建立在 `AI-Base` 之上，主要负责：

- 把 AI 页面工厂接入宿主
- 注册面向代码场景的菜单动作
- 注册一批 IDE/工程工具给 Agent 使用

对应的插件入口是 `AndroidAssistantPluginApplication`。

## 3. 初始化流程

### 3.1 `AIPluginApplication`

`AI-Base` 初始化时主要做了这些事情：

- 注册 domain 菜单动作 `OpenAIPageAction`
- 注册 AI 设置构建器
- 创建并注册 `LLMService`
- 创建并注册 `AIPageService`
- 创建并注册 `AgentService`

这说明 `AI-Base` 是按服务化思路设计的。  
宿主和其他插件不需要直接操作页面类，只需要拿服务即可。

### 3.2 `AndroidAssistantPluginApplication`

`Android-Assistant` 初始化时主要做了这些事情：

- 在 AI 菜单后注册代码总结动作
- 注册 `AIPageFactory`
- 向 `AgentService` 注册一批工具：
  - 获取当前文件
  - 读取文件
  - 列出文件
  - 搜索文件
  - 写文件
  - 编辑文件

这意味着 `Android-Assistant` 的本质是：

- 给 Agent 一个“工程内可执行工具箱”
- 让 AI 真正能和 IDE 当前上下文交互

## 4. AI 页面模型

AI 页面不是简单的聊天框，而是通过一组接口抽象出来的。

核心对象包括：

- `AIPage`
- `AIPageController`
- `AIPageType`
- `ChatMessage` 模型

### 4.1 `AIPage`

它定义了 AI 工具页的基础抽象：

- 页面 ID
- 控制器入口
- 页面类型

当前默认页面类型是聊天页。

### 4.2 `AIPageController`

这是 UI 与 Agent 之间最关键的桥梁，负责：

- 维护消息列表
- 添加消息
- 删除消息
- 更新消息
- 处理生成中的消息占位
- 切回 UI 线程执行更新

也就是说，Agent 并不直接操作 RecyclerView 或具体 Fragment，而是通过 `AIPageController` 更新页面状态。

### 4.3 `ChatMessage`

消息模型不仅有 `user / assistant / system`，还包含 `tool` 消息。  
这很重要，因为这代表系统把“工具调用过程”当成一等公民纳入了对话历史。

## 5. 聊天执行链路

AI 能力的主链路大致如下：

1. 用户从菜单执行 `OpenAIPageAction`
2. `DomainPageService` 打开 `AIPage`
3. 页面通过 `AIPageController` 收集用户输入
4. `AgentService.chat()` 开始一次会话
5. `AgentService` 通过 `LLMService` 获取聊天客户端
6. 构造系统提示词，并把当前注册工具注入执行器
7. `AgentExecutor` 负责流式调用模型、处理 tool call、回写 UI

## 6. `AgentService` 的职责

`AgentServiceImpl` 负责整个 Agent 会话调度，核心职责有：

- 注册/注销工具
- 返回当前可用工具列表
- 发起一次 chat
- 取消当前执行
- 控制并发，避免同一时间启动多个执行器

它内部有几个关键设计点：

- 使用 `CopyOnWriteArrayList` 保存工具
- 使用 `AtomicBoolean` 控制“同一时间只跑一个 Agent”
- 使用 `AtomicReference` 持有当前执行器

这说明当前 AI 模块的并发模型是“单活动会话”。

## 7. `AgentExecutor` 的职责

`AgentExecutor` 是 AI 模块里真正干活的对象，负责：

- 将 UI 消息转换成模型请求消息
- 处理流式输出
- 处理 tool call
- 将工具结果写回聊天记录
- 管理“思考中”或工具调用中的占位消息

它体现的是典型 Agent 执行模型：

- 模型输出文本
- 模型请求工具
- 工具执行返回结果
- 模型继续生成

因此 `AI-Base` 并不只是接一个普通 chat API，而是实现了基本的 agent loop。

## 8. `LLMService` 的角色

`LLMService` 是模型调用的统一入口。  
当前 AI 模块不会让页面直接 new 某个 client，而是通过服务拿任务类型对应的 client。

这带来两个直接好处：

- 模型供应商可以替换
- 不同任务类型可以使用不同 client 或不同配置

对框架来说，`LLMService` 是 AI 侧最核心的服务抽象之一。

## 9. Android Assistant 提供的工程工具

`Android-Assistant` 注册的工具代表它的真实定位：  
不是泛聊天，而是“项目内助手”。

当前可见的工具能力包括：

- 获取当前文件
- 读取文件
- 列出文件
- 搜索文件
- 写文件
- 编辑文件

这批工具大致对应两类诉求：

- 读上下文
- 改代码/改文件

也就是说，Android Assistant 已经具备了最基础的仓库级 Agent 能力闭环。

## 10. AI 模块与 Rapid API 的关系

AI 插件并没有绕开 Rapid，而是深度建立在现有 API 上：

- `Domain API`
  - 用于菜单动作与工具页打开
- `Service API`
  - 用于注册 `LLMService / AgentService / AIPageService`
- `Program API`
  - 用于插件化加载与初始化
- `Project API`
  - 在构造系统提示词时感知当前激活工程类型

这意味着 AI 模块不是宿主里的特殊 case，而是标准插件能力的一个成功样例。

## 11. 当前设计的特点

### 11.1 优点

- 服务边界清晰
- 页面与执行器解耦
- 工具注册机制简单直接
- 已经具备基本 agent loop
- 能感知当前项目上下文

### 11.2 当前约束

- 同时只支持一个活动执行器
- 工具集仍然偏 IDE 内部文件操作
- 不同工程类型的上下文增强还有限
- 更复杂的多轮任务规划仍需要继续演进

## 12. 二次开发建议

如果要继续扩展 AI 模块，通常有三条路径。

### 12.1 增加工具

最直接也最有效：

- 定义新的 `AgentTool`
- 在插件初始化时注册到 `AgentService`

适合：

- 构建日志分析
- 当前光标/选区读取
- 符号搜索
- 运行命令
- 项目结构感知

### 12.2 扩展页面

适合：

- 多页面类型
- 聊天外的任务流界面
- 工具调用可视化
- 会话历史管理

### 12.3 扩展模型与配置体系

适合：

- 支持更多 provider
- 区分 chat / completion / embedding / agent 模型
- 增加项目级或用户级模型设置

## 13. 总结

AI 模块在 IPE 中已经不是“附属功能”，而是一套比较清晰的插件式系统：

- `AI-Base` 负责基础设施
- `Android-Assistant` 负责 IDE 场景接入
- `AgentService` 负责会话调度
- `AgentExecutor` 负责执行 loop
- `AIPageController` 负责 UI 状态同步

如果你要理解或改造这部分代码，优先抓住四个入口：

- `AIPluginApplication`
- `AndroidAssistantPluginApplication`
- `AgentServiceImpl`
- `AIPageController`
