# OpenCode AI Coding CLI 调研报告

> 仓库地址：https://github.com/sst/opencode
> 技术栈：TypeScript + Bun + Vercel AI SDK + Go TUI
> 调研日期：2026-02-28

---

## 一、整体架构

OpenCode 采用 Client/Server 架构，Bun HTTP 后端 + Go TUI 前端，通过 HTTP + SSE 通信。

### 1.1 核心目录结构

```
packages/opencode/src/
├── session/
│   ├── prompt.ts        # 外层 agent loop（while 循环）
│   ├── processor.ts     # 内层 stream 处理（消费 fullStream 事件）
│   ├── llm.ts           # 封装 AI SDK 的 streamText 调用
│   ├── message-v2.ts    # 消息结构定义与转换
│   ├── system.ts        # 系统提示词组装
│   ├── index.ts         # Session CRUD / 持久化
│   └── compaction.ts    # 上下文压缩
├── tool/
│   ├── tool.ts          # 工具定义框架 (Tool.define)
│   ├── bash.ts          # Bash 工具
│   ├── edit.ts          # 文件编辑工具（9种匹配策略）
│   ├── read.ts          # 文件读取工具
│   ├── write.ts         # 文件写入工具
│   ├── grep.ts          # 内容搜索工具
│   ├── glob.ts          # 文件搜索工具
│   ├── task.ts          # 子 Agent 工具
│   └── registry.ts      # 工具注册表
├── provider/
│   └── provider.ts      # 多模型 Provider 管理
└── permission/
    └── next.ts          # 权限系统
```

### 1.2 核心类关系

```
prompt.ts: loop()                    ← 外层 while(true) 循环
  ├── resolveTools()                 ← 将 Tool.Info 转为 AI SDK tool() 格式
  ├── processor.ts: process()        ← 内层流式事件处理
  │     └── llm.ts: stream()         ← 封装 AI SDK streamText()
  │           └── streamText({tools, messages, model})
  │                 ├── text-delta → UI 实时推送
  │                 ├── tool-call → AI SDK 自动调用 execute()
  │                 ├── tool-result → 工具结果返回
  │                 └── finish-step → finishReason
  └── 检查 finishReason → "tool-calls" 继续 / "stop" 退出
```

---

## 二、双层循环架构——Agent Loop 核心设计

### 2.1 外层循环：prompt.ts 的 `loop()` 函数

```typescript
// packages/opencode/src/session/prompt.ts
export const loop = fn(LoopInput, async (input) => {
  let step = 0
  while (true) {
    // 1. 从磁盘加载最新消息历史（包含之前所有工具结果）
    let msgs = await MessageV2.filterCompacted(MessageV2.stream(sessionID))

    // 2. 反向查找最后的用户消息和助手消息
    let lastUser, lastAssistant, lastFinished
    for (let i = msgs.length - 1; i >= 0; i--) {
      // ...
    }

    // 3. 关键退出条件
    if (
      lastAssistant?.finish &&
      !["tool-calls", "unknown"].includes(lastAssistant.finish) &&
      lastUser.id < lastAssistant.id
    ) {
      break  // finishReason 不是 "tool-calls" → 模型完成了最终回答
    }

    step++
    const maxSteps = agent.steps ?? Infinity
    const isLastStep = step >= maxSteps

    // 4. 特殊任务处理
    if (task?.type === "subtask") { /* 执行子 Agent */ continue }
    if (task?.type === "compaction") { /* 压缩上下文 */ continue }

    // 5. 正常处理：组装工具，调用 processor
    const tools = await resolveTools({agent, session, model, ...})
    const result = await processor.process({
      messages: MessageV2.toModelMessages(msgs, model),
      tools, model, system, ...
    })

    // 6. 根据处理结果决定下一步
    if (structuredOutput !== undefined) break  // 结构化输出完成
    if (result === "stop") break               // 被阻塞或出错
    if (result === "compact") { /* 创建压缩任务 */ }
    continue  // 继续下一轮（通常是因为 finishReason === "tool-calls"）
  }
})
```

**退出逻辑的核心判断**：
- `finishReason === "tool-calls"` → 模型返回了工具调用，继续循环
- `finishReason === "unknown"` → 未知原因，也继续循环（安全起见）
- `finishReason === "stop"` → 模型正常结束，退出
- `finishReason === "length"` → token 用尽，退出
- 其他 → 退出

### 2.2 内层循环：processor.ts 的 `process()` 函数

```typescript
// packages/opencode/src/session/processor.ts
const processor = SessionProcessor.create()

async process(streamInput) {
  while (true) {  // 重试循环
    try {
      let currentText: MessageV2.TextPart | undefined
      const stream = await LLM.stream(streamInput)

      // 消费 fullStream 事件流
      for await (const value of stream.fullStream) {
        input.abort.throwIfAborted()

        switch (value.type) {
          // ===== 推理内容（思维链）=====
          case "reasoning-start":
            // 创建 ReasoningPart，状态初始化
            break
          case "reasoning-delta":
            // 增量追加推理文本
            break
          case "reasoning-end":
            // 推理结束，记录时间戳
            break

          // ===== 工具调用事件 =====
          case "tool-input-start":
            // 创建 ToolPart，状态 = pending
            toolcalls[value.toolCallId] = toolPart
            break
          case "tool-input-delta":
            break  // 忽略参数增量（AI SDK 内部处理）
          case "tool-input-end":
            break  // 忽略

          case "tool-call":
            // 参数已完整解析，状态 → running
            // AI SDK 此时已经开始异步调用 execute()
            // Doom Loop 检测：检查最近 3 次是否相同工具+相同参数
            if (lastThree.length === DOOM_LOOP_THRESHOLD &&
                lastThree.every(p =>
                  p.tool === value.toolName &&
                  JSON.stringify(p.state.input) === JSON.stringify(value.input)
                )) {
              await PermissionNext.ask({permission: "doom_loop", ...})
            }
            break

          case "tool-result":
            // 工具执行完成，状态 → completed
            // 记录输出、元数据、耗时、附件
            break

          case "tool-error":
            // 工具执行失败，状态 → error
            // 如果是权限拒绝则设置 blocked = true
            break

          // ===== 文本输出事件 =====
          case "text-start":
            // 初始化 TextPart
            break
          case "text-delta":
            // 增量追加文本，实时推送到 UI
            currentText.text += value.text
            await Session.updatePartDelta({...})
            break
          case "text-end":
            // 文本结束，去除首尾空白
            break

          // ===== 步骤事件 =====
          case "start-step":
            // 记录快照
            break
          case "finish-step":
            // 记录 finishReason、token 用量、成本
            input.assistantMessage.finish = value.finishReason
            break
        }
      }

      return needsCompaction ? "compact" : blocked ? "stop" : "continue"
    } catch (e) {
      // 错误处理、重试逻辑
    }
  }
}
```

### 2.3 完整流转示例

```
用户输入: "帮我修复 src/app.ts 中的 bug"
    │
    ▼
┌──────────────────── 外层 while(true) ────────────────────┐
│  step 1:                                                   │
│  ├─ 加载消息历史                                            │
│  ├─ resolveTools() → 组装工具                              │
│  ├─ processor.process()                                    │
│  │   └─ LLM.stream() → streamText()                       │
│  │       ├─ text-delta: "让我先读一下文件..."               │
│  │       ├─ tool-call: read({filePath: "src/app.ts"})     │
│  │       ├─ tool-result: {output: "文件内容..."}           │
│  │       └─ finish-step: {finishReason: "tool-calls"}     │
│  ├─ finishReason = "tool-calls" → 不退出                   │
│  └─ continue                                               │
│                                                             │
│  step 2:                                                   │
│  ├─ 重新加载消息历史（含 step1 的工具结果）                  │
│  ├─ processor.process()                                    │
│  │   └─ streamText() 事件流:                                │
│  │       ├─ text-delta: "发现了问题，修复如下..."           │
│  │       ├─ tool-call: edit({filePath: "src/app.ts",...})  │
│  │       ├─ tool-result: {output: "编辑成功"}              │
│  │       └─ finish-step: {finishReason: "tool-calls"}     │
│  └─ continue                                               │
│                                                             │
│  step 3:                                                   │
│  ├─ processor.process()                                    │
│  │   └─ streamText() 事件流:                                │
│  │       ├─ text-delta: "Bug 已修复。主要改动是..."        │
│  │       └─ finish-step: {finishReason: "stop"}           │
│  ├─ finishReason = "stop" → 退出循环！                     │
│  └─ break                                                  │
└────────────────────────────────────────────────────────────┘
```

---

## 三、LLM 调用层：llm.ts

### 3.1 `LLM.stream()` 函数

```typescript
// packages/opencode/src/session/llm.ts
export namespace LLM {
  export async function stream(input: StreamInput): Promise<StreamOutput> {
    // 1. 并行获取模型配置、Provider、认证信息
    const [language, config, provider, auth] = await Promise.all([...])

    // 2. 组装系统提示词
    const system = [
      ...agentPrompts,
      ...providerDefaults,
      ...customPrompts,
      ...userInstructions,
    ]

    // 3. 解析参数（temperature, topP, topK）
    const params = resolveParams(config, agent, model)

    // 4. 调用 AI SDK 的 streamText
    return streamText({
      temperature: params.temperature,
      topP: params.topP,
      topK: params.topK,
      providerOptions: { ... },

      // 工具定义（带 execute 回调）
      tools,
      activeTools: Object.keys(tools).filter(x => x !== "invalid"),
      toolChoice: input.toolChoice,

      // 不传 maxSteps！默认 1 轮
      // AI SDK 每次 streamText 只执行：模型生成 → 工具执行 → 结束

      maxOutputTokens,
      abortSignal: input.abort,
      maxRetries: input.retries ?? 0,
      messages: [
        ...system.map(x => ({ role: "system", content: x })),
        ...input.messages,
      ],
      model: wrapLanguageModel({ model: language, middleware: [...] }),

      // 工具调用修复：当模型返回不存在的工具名时
      experimental_repairToolCall(failed) {
        // 先尝试小写匹配
        const lower = failed.toolCall.toolName.toLowerCase()
        const match = Object.keys(tools).find(k => k.toLowerCase() === lower)
        if (match) return { ...failed.toolCall, toolName: match }
        // 否则重定向到 "invalid" 占位工具
        return { toolName: "invalid", args: { reason: `工具不存在: ${failed.toolCall.toolName}` } }
      },
    })
  }
}
```

### 3.2 关键设计：不传 maxSteps

OpenCode **不使用** AI SDK 的 `maxSteps` 多轮工具调用机制。每次 `streamText` 只执行一轮：
1. 模型生成回复（可能包含文本 + tool_calls）
2. AI SDK 自动执行注册的 `execute()` 回调
3. 返回 `finishReason`
4. 这一轮结束

多轮工具调用由 `prompt.ts` 的外层 `while(true)` 手动驱动。

### 3.3 LiteLLM 兼容性处理

```typescript
// 当使用 LiteLLM 代理且消息历史含 tool_calls 但当前无工具时
// 注入 _noop 占位工具以满足 API 验证
if (isLiteLLM && hasToolCalls(input.messages) && Object.keys(tools).length === 0) {
  tools["_noop"] = tool({
    description: "Placeholder tool",
    inputSchema: jsonSchema({ type: "object", properties: {} }),
    execute: async () => ({}),
  })
}
```

---

## 四、工具定义框架：tool.ts

### 4.1 `Tool.define()` 工厂函数

```typescript
// packages/opencode/src/tool/tool.ts
import z from "zod"

export namespace Tool {
  // 工具执行上下文
  export type Context<M extends Metadata = Metadata> = {
    sessionID: string
    messageID: string
    agent: string
    abort: AbortSignal
    callID?: string
    messages: MessageV2.WithParts[]
    metadata(input: { title?: string; metadata?: M }): void
    ask(input: Omit<PermissionNext.Request, "id" | "sessionID" | "tool">): Promise<void>
  }

  // 工具信息接口
  export interface Info<Parameters extends z.ZodType = z.ZodType, M extends Metadata = Metadata> {
    id: string
    init: (ctx?: InitContext) => Promise<{
      description: string
      parameters: Parameters
      execute(args: z.infer<Parameters>, ctx: Context): Promise<{
        title: string
        metadata: M
        output: string
        attachments?: Omit<MessageV2.FilePart, "id" | "sessionID" | "messageID">[]
      }>
      formatValidationError?(error: z.ZodError): string
    }>
  }

  // 工厂函数
  export function define<Parameters extends z.ZodType, Result extends Metadata>(
    id: string,
    init: Info<Parameters, Result>["init"]
        | Awaited<ReturnType<Info<Parameters, Result>["init"]>>,
  ): Info<Parameters, Result> {
    return {
      id,
      init: async (initCtx) => {
        const toolInfo = init instanceof Function ? await init(initCtx) : init
        const execute = toolInfo.execute

        // 包装 execute：参数验证 + 输出截断
        toolInfo.execute = async (args, ctx) => {
          // Zod 参数验证
          try {
            toolInfo.parameters.parse(args)
          } catch (error) {
            if (error instanceof z.ZodError && toolInfo.formatValidationError) {
              throw new Error(toolInfo.formatValidationError(error), { cause: error })
            }
            throw new Error(
              `The ${id} tool was called with invalid arguments: ${error}.\n` +
              `Please rewrite the input so it satisfies the expected schema.`,
              { cause: error },
            )
          }

          // 调用原始 execute
          const result = await execute(args, ctx)

          // 自动输出截断
          if (result.metadata.truncated !== undefined) {
            return result
          }
          const truncated = await Truncate.output(result.output, {}, initCtx?.agent)
          return {
            ...result,
            output: truncated.content,
            metadata: {
              ...result.metadata,
              truncated: truncated.truncated,
              ...(truncated.truncated && { outputPath: truncated.outputPath }),
            },
          }
        }

        return toolInfo
      },
    }
  }
}
```

### 4.2 工具到 AI SDK 的转换：`resolveTools()`

```typescript
// packages/opencode/src/session/prompt.ts 中的 resolveTools()
export async function resolveTools(input: { agent, session, model, ... }) {
  const tools: Record<string, AITool> = {}

  // 1. 从 ToolRegistry 获取所有已初始化的工具
  for (const item of await ToolRegistry.tools(...)) {
    // 将 Zod schema 转为 JSON Schema，再根据 Provider 做适配
    const schema = ProviderTransform.schema(input.model, z.toJSONSchema(item.parameters))

    // 2. 使用 AI SDK 的 tool() 函数创建 CoreTool
    tools[item.id] = tool({
      id: item.id,
      description: item.description,
      inputSchema: jsonSchema(schema),

      // execute 回调——当 AI SDK 收到模型的 tool_calls 时自动调用
      async execute(args, options) {
        const ctx = context(args, options)      // 桥接上下文
        await Plugin.trigger("tool.execute.before", ...)  // 插件钩子
        const result = await item.execute(args, ctx)       // 调用 opencode 工具
        await Plugin.trigger("tool.execute.after", ...)    // 插件钩子
        return result
      },
    })
  }

  // 3. MCP 工具也类似处理
  for (const [key, item] of Object.entries(await MCP.tools())) {
    tools[key] = tool({ ... })
  }

  return tools
}
```

**关键点**：`execute` 回调被直接注册到 AI SDK 的 `tool()` 中，由 AI SDK 在流式过程中自动调用，OpenCode 不需要手动解析 tool_calls 或手动调用工具。

---

## 五、消息结构：message-v2.ts

### 5.1 消息 Part 类型

```typescript
// packages/opencode/src/session/message-v2.ts
export const Part = z.discriminatedUnion("type", [
  TextPart,         // 文本内容
  SubtaskPart,      // 子任务
  ReasoningPart,    // 推理过程（思维链）
  FilePart,         // 文件/媒体附件
  ToolPart,         // 工具调用（含完整状态机）
  StepStartPart,    // 步骤开始标记
  StepFinishPart,   // 步骤结束（含 token 用量）
  SnapshotPart,     // 快照
  PatchPart,        // 代码补丁
  AgentPart,        // Agent 调用
  RetryPart,        // 重试记录
  CompactionPart,   // 上下文压缩标记
])
```

### 5.2 工具状态机

```typescript
export const ToolState = z.discriminatedUnion("status", [
  ToolStatePending,    // { status: "pending", input, raw }
  ToolStateRunning,    // { status: "running", input, title?, metadata?, startedAt }
  ToolStateCompleted,  // { status: "completed", input, output, title, metadata, time, attachments? }
  ToolStateError,      // { status: "error", input, error, startedAt?, endedAt? }
])

// 状态流转：pending → running → completed / error
```

### 5.3 `toModelMessages()` 函数

将内部消息格式转为 AI SDK 兼容格式，关键逻辑：

```typescript
export function toModelMessages(msgs: WithParts[], model: Model.Info): CoreMessage[] {
  const result: CoreMessage[] = []

  for (const msg of msgs) {
    if (msg.role === "user") {
      // 用户消息直接转换
      result.push({ role: "user", content: [...] })
    }

    if (msg.role === "assistant") {
      const assistantParts = []
      const toolResults = []

      for (const part of msg.parts) {
        switch (part.type) {
          case "text":
            assistantParts.push({ type: "text", text: part.text })
            break

          case "tool":
            // assistant 消息中的 tool-call 部分
            assistantParts.push({
              type: "tool-call",
              toolCallId: part.id,
              toolName: part.tool,
              args: part.state.input,
            })

            // 对应的 tool-result
            if (part.state.status === "completed") {
              toolResults.push({
                type: "tool-result",
                toolCallId: part.id,
                toolName: part.tool,
                result: toModelOutput(part.state.output),
              })
            } else if (part.state.status === "error") {
              toolResults.push({
                type: "tool-result",
                toolCallId: part.id,
                toolName: part.tool,
                result: { type: "text", value: part.state.error },
                isError: true,
              })
            } else {
              // pending / running → 也当作 error 处理，防止悬挂引用
              toolResults.push({
                type: "tool-result",
                toolCallId: part.id,
                toolName: part.tool,
                result: { type: "text", value: "Tool execution was interrupted" },
                isError: true,
              })
            }
            break

          case "reasoning":
            // 推理内容（思维链）
            break
        }
      }

      result.push({ role: "assistant", content: assistantParts })
      if (toolResults.length > 0) {
        result.push({ role: "tool", content: toolResults })
      }
    }
  }

  // 针对不同 Provider 处理媒体附件
  // Anthropic/Google 支持 tool result 内嵌图片
  // OpenAI 需要单独的 user message 承载图片
  handleMediaAttachments(result, model)

  return result
}
```

**关键点**：
- pending / running 状态的工具也会被转为 error 类型的 tool-result，防止消息历史中出现没有结果的 tool-call
- 不同 Provider 对图片附件的处理方式不同

---

## 六、具体工具实现

### 6.1 ReadTool（文件读取）

```typescript
// packages/opencode/src/tool/read.ts
export const ReadTool = Tool.define("read", {
  description: DESCRIPTION,
  parameters: z.object({
    filePath: z.string().describe("The absolute path to the file or directory to read"),
    offset: z.coerce.number().describe("The line number to start reading from (1-indexed)").optional(),
    limit: z.coerce.number().describe("The maximum number of lines to read (defaults to 2000)").optional(),
  }),

  async execute(params, ctx) {
    // 1. 路径解析（相对路径 → 绝对路径）
    const resolvedPath = path.resolve(instanceDir, params.filePath)

    // 2. 外部目录访问检查
    if (isExternalDir(resolvedPath)) {
      await ctx.ask({ permission: "read", paths: [resolvedPath] })
    }

    // 3. 文件不存在 → 模糊匹配建议
    if (!fs.existsSync(resolvedPath)) {
      const suggestions = await findSimilarFiles(resolvedPath)
      return { output: `File not found. Did you mean: ${suggestions}` }
    }

    // 4. 目录 → 列出内容
    if (stat.isDirectory()) {
      const entries = await fs.readdir(resolvedPath, { withFileTypes: true })
      // 排序：目录在前，文件在后
      return { output: formatDirectoryListing(entries) }
    }

    // 5. 图片/PDF → base64 附件
    if (isImage(resolvedPath) || isPDF(resolvedPath)) {
      const data = await fs.readFile(resolvedPath)
      return {
        output: `[Binary file: ${path.basename(resolvedPath)}]`,
        attachments: [{ source: data.toString("base64"), mediaType: ... }],
      }
    }

    // 6. 二进制文件检测
    if (await isBinaryFile(resolvedPath)) {
      return { output: "This is a binary file and cannot be displayed as text" }
    }

    // 7. 文本文件读取（带行号、分页、截断）
    const lines = []
    const stream = fs.createReadStream(resolvedPath)
    const rl = readline.createInterface({ input: stream })
    let lineNum = 0
    let totalBytes = 0
    const MAX_LINE_LENGTH = 2000
    const MAX_BYTES = 50 * 1024  // 50KB

    for await (const line of rl) {
      lineNum++
      if (lineNum < offset) continue
      if (lineNum >= offset + limit) break

      let displayLine = line
      if (line.length > MAX_LINE_LENGTH) {
        displayLine = line.substring(0, MAX_LINE_LENGTH) + "... (truncated)"
      }

      totalBytes += displayLine.length
      if (totalBytes > MAX_BYTES) break

      lines.push(`${lineNum}\t${displayLine}`)
    }

    return {
      title: relativePath,
      output: lines.join("\n"),
      metadata: { preview: lines.slice(0, 3).join("\n"), truncated: ... },
    }
  },
})
```

**二进制文件检测**：
```typescript
async function isBinaryFile(filePath: string): Promise<boolean> {
  // 1. 扩展名检测
  const BINARY_EXTENSIONS = [".zip", ".exe", ".wasm", ".png", ".jpg", ...]
  if (BINARY_EXTENSIONS.includes(ext)) return true

  // 2. 启发式检测：读取前 4096 字节
  const buffer = Buffer.alloc(4096)
  const { bytesRead } = await fd.read(buffer, 0, 4096, 0)

  // 包含 null 字节 → 二进制
  if (buffer.includes(0x00)) return true

  // 超过 30% 非可打印字符 → 二进制
  let nonPrintable = 0
  for (let i = 0; i < bytesRead; i++) {
    const byte = buffer[i]
    if (byte < 0x20 && byte !== 0x09 && byte !== 0x0a && byte !== 0x0d) {
      nonPrintable++
    }
  }
  return nonPrintable / bytesRead > 0.3
}
```

### 6.2 EditTool（文件编辑——9种匹配策略）

```typescript
// packages/opencode/src/tool/edit.ts
export const EditTool = Tool.define("edit", {
  description: DESCRIPTION,
  parameters: z.object({
    filePath: z.string(),
    oldString: z.string().describe("The text to replace (empty = create new file)"),
    newString: z.string().describe("The replacement text"),
    replaceAll: z.boolean().optional(),
  }),

  async execute(params, ctx) {
    // 1. 验证
    if (params.oldString === params.newString) {
      return { output: "Error: oldString and newString are identical" }
    }

    // 2. 文件锁
    return FileTime.withLock(params.filePath, async () => {
      // 3. 创建新文件（oldString 为空）
      if (params.oldString === "") {
        await ctx.ask({ permission: "write", ... })
        await fs.writeFile(params.filePath, params.newString)
        return { output: "File created successfully" }
      }

      // 4. 读取原文件
      const original = await fs.readFile(params.filePath, "utf-8")

      // 5. 智能替换（9种策略级联）
      const result = replace(original, params.oldString, params.newString, params.replaceAll)
      if (!result.success) {
        return { output: `Error: ${result.error}` }
      }

      // 6. 权限确认（附带 diff 预览）
      await ctx.ask({ permission: "edit", paths: [params.filePath], diff: result.diff })

      // 7. 写入文件
      await fs.writeFile(params.filePath, result.content)

      // 8. LSP 诊断（最多 20 条）
      const diagnostics = await LSP.diagnostics(params.filePath)
      const errors = diagnostics.filter(d => d.severity === "error").slice(0, 20)

      return {
        title: relativePath,
        output: formatOutput(result, errors),
        metadata: { additions, deletions },
      }
    })
  },
})
```

**9种匹配策略（级联尝试）**：

```typescript
function replace(
  original: string,
  oldString: string,
  newString: string,
  replaceAll?: boolean
): ReplaceResult {
  // 统一换行符
  const normalizedOriginal = original.replace(/\r\n/g, "\n")
  const normalizedOld = oldString.replace(/\r\n/g, "\n")

  // 按顺序尝试各种匹配策略
  const replacers = [
    new SimpleReplacer(),
    new LineTrimmedReplacer(),
    new BlockAnchorReplacer(),
    new WhitespaceNormalizedReplacer(),
    new IndentationFlexibleReplacer(),
    new EscapeNormalizedReplacer(),
    new TrimmedBoundaryReplacer(),
    new ContextAwareReplacer(),
    new MultiOccurrenceReplacer(),  // 仅在 replaceAll=true 时启用
  ]

  for (const replacer of replacers) {
    const result = replacer.replace(normalizedOriginal, normalizedOld, newString)
    if (result.success) return result
  }

  return { success: false, error: "Could not find matching text in file" }
}
```

**各策略详解**：

| # | 策略 | 匹配方式 | 适用场景 |
|---|------|----------|----------|
| 1 | SimpleReplacer | 精确字符串匹配 | 完全一致的文本 |
| 2 | LineTrimmedReplacer | 逐行去除首尾空格后匹配 | 缩进略有差异 |
| 3 | BlockAnchorReplacer | 首行/末行作为锚点，Levenshtein 相似度匹配 | 中间内容有微小差异 |
| 4 | WhitespaceNormalizedReplacer | 所有空白字符折叠为单个空格 | 空格/Tab/换行差异 |
| 5 | IndentationFlexibleReplacer | 去除公共缩进前缀后匹配 | 整体缩进偏移 |
| 6 | EscapeNormalizedReplacer | 处理转义序列（\n, \t 等） | LLM 转义字符问题 |
| 7 | TrimmedBoundaryReplacer | 逐行 trim 后按块匹配 | 边界空白差异 |
| 8 | ContextAwareReplacer | 锚点行 + ≥50% 中间行相似度 | 大段代码的局部匹配 |
| 9 | MultiOccurrenceReplacer | 允许多处匹配 | replaceAll=true 场景 |

**BlockAnchorReplacer 的 Levenshtein 阈值**：
- 单个候选匹配：阈值 0.0（只要锚点匹配就行）
- 多个候选匹配：阈值 0.3（需要更高相似度来区分）

### 6.3 BashTool（命令执行）

```typescript
// packages/opencode/src/tool/bash.ts
export const BashTool = Tool.define("bash", {
  description: DESCRIPTION,
  parameters: z.object({
    command: z.string().describe("The bash command to execute"),
    timeout: z.number().optional().describe("Timeout in milliseconds (default: 120000)"),
    workdir: z.string().optional(),
    description: z.string().describe("A 5-10 word description of what this command does"),
  }),

  async execute(params, ctx) {
    const timeout = Math.min(params.timeout ?? 120_000, 600_000)  // 最大 10 分钟

    // 1. 使用 tree-sitter 解析 bash 命令
    const parsed = await parseBashCommand(params.command)

    // 2. 提取文件路径操作，检查外部目录
    const externalDirs = extractExternalDirectories(parsed)
    for (const dir of externalDirs) {
      await ctx.ask({ permission: "external_directory", paths: [dir] })
    }

    // 3. 命令权限检查
    await ctx.ask({
      permission: "bash",
      command: params.command,
      description: params.description,
    })

    // 4. 启动子进程
    const child = spawn("sh", ["-c", params.command], {
      cwd: params.workdir ?? instanceDir,
      env: shellEnv,
      detached: process.platform !== "win32",
      stdio: ["pipe", "pipe", "pipe"],
    })

    // 5. 收集输出（截断到 30000 字符）
    let output = ""
    const MAX_OUTPUT = 30_000
    child.stdout.on("data", chunk => {
      output += chunk.toString()
      if (output.length > MAX_OUTPUT) {
        output = output.slice(0, MAX_OUTPUT) + "\n... (output truncated)"
      }
    })
    child.stderr.on("data", chunk => { /* 同上 */ })

    // 6. 超时处理
    const timer = setTimeout(() => {
      process.kill(-child.pid!, "SIGTERM")  // 杀掉进程组
    }, timeout + 100)

    // 7. 中止处理
    ctx.abort.addEventListener("abort", () => {
      process.kill(-child.pid!, "SIGTERM")
    })

    // 8. 等待完成
    const exitCode = await new Promise<number>(resolve => {
      child.on("exit", code => resolve(code ?? 1))
    })

    return {
      title: params.description || params.command.slice(0, 50),
      output: `Exit code: ${exitCode}\n${output}`,
      metadata: { exitCode, truncated: output.length > MAX_OUTPUT },
    }
  },
})
```

**tree-sitter 命令解析**：OpenCode 使用 tree-sitter WASM 解析器分析 bash 语法树，提取 `cd`、`rm`、`cp`、`mv`、`mkdir`、`touch`、`chmod`、`chown`、`cat` 等命令中的文件路径，用于权限检查。

---

## 七、系统提示词：system.ts

### 7.1 Provider 适配

```typescript
// packages/opencode/src/session/system.ts
export namespace SystemPrompt {
  // 根据模型 Provider 选择不同的 prompt 模板
  export function provider(model: Model.Info): string {
    switch (model.id) {
      case "gpt-5": return CodexPrompt
      case /^gpt|^o-/: return BeastPrompt     // GPT/O-series
      case /^gemini/: return GeminiPrompt
      case /^claude/: return AnthropicPrompt
      case /^trinity/: return TrinityPrompt
      default: return AnthropicPrompt          // 默认用 Anthropic
    }
  }

  // 生成环境信息
  export function environment(model: Model.Info): string {
    return [
      `Model: ${model.name} (${model.provider})`,
      `Working directory: ${instanceDir}`,
      `Git: ${gitStatus}`,
      `Platform: ${process.platform}`,
      `Date: ${new Date().toISOString().split("T")[0]}`,
    ].join("\n")
  }
}
```

---

## 八、安全机制

### 8.1 权限系统

所有文件修改、命令执行都通过 `ctx.ask()` 请求用户确认：

```typescript
// 读取外部目录
await ctx.ask({ permission: "read", paths: [resolvedPath] })

// 编辑文件（附带 diff 预览）
await ctx.ask({ permission: "edit", paths: [filePath], diff: result.diff })

// 执行命令
await ctx.ask({ permission: "bash", command: cmd, description: desc })

// 外部目录访问
await ctx.ask({ permission: "external_directory", paths: [dir] })
```

### 8.2 Doom Loop 检测

```typescript
// processor.ts 中检测连续相同工具调用
const DOOM_LOOP_THRESHOLD = 3

case "tool-call":
  const lastThree = parts.slice(-DOOM_LOOP_THRESHOLD)
  if (
    lastThree.length === DOOM_LOOP_THRESHOLD &&
    lastThree.every(p =>
      p.type === "tool" &&
      p.tool === value.toolName &&
      JSON.stringify(p.state.input) === JSON.stringify(value.input)
    )
  ) {
    await PermissionNext.ask({ permission: "doom_loop", ... })
  }
  break
```

### 8.3 工具调用修复

```typescript
// llm.ts 中的 experimental_repairToolCall
experimental_repairToolCall(failed) {
  // 1. 尝试大小写不敏感匹配
  const lower = failed.toolCall.toolName.toLowerCase()
  const match = Object.keys(tools).find(k => k.toLowerCase() === lower)
  if (match) {
    return { ...failed.toolCall, toolName: match }
  }
  // 2. 重定向到 invalid 占位工具（返回错误信息给模型）
  return {
    toolName: "invalid",
    args: { reason: `Tool not found: ${failed.toolCall.toolName}` },
  }
}
```

### 8.4 输出截断

```typescript
// tool.ts 中自动截断
const truncated = await Truncate.output(result.output, {}, initCtx?.agent)
// ReadTool: 50KB 限制、2000 字符/行限制、2000 行限制
// BashTool: 30000 字符限制
```

---

## 九、上下文管理

### 9.1 上下文压缩（Compaction）

当 token 用量超过 90% 上限时自动触发：

```typescript
// processor.ts finish-step 中
case "finish-step":
  const totalTokens = value.usage.totalTokens
  const maxTokens = model.maxInputTokens * 0.9
  if (totalTokens > maxTokens) {
    needsCompaction = true
  }
  break

// prompt.ts 中处理压缩
if (result === "compact") {
  // 创建压缩任务：将历史消息总结为摘要
  task = { type: "compaction" }
}
```

### 9.2 消息持久化

```typescript
// 每步结果都持久化到磁盘
Session.updatePart({ sessionID, messageID, part })
Session.updatePartDelta({ sessionID, messageID, partID, delta })

// 下一轮循环从磁盘重新加载
let msgs = await MessageV2.filterCompacted(MessageV2.stream(sessionID))
```

---

## 十、与我们 AI 插件的对比

| 设计要素 | OpenCode | 我们的 AI 插件 |
|---------|----------|---------------|
| **Agent Loop** | 外层 `while(true)` + 内层 `for await (fullStream)` | 同步 `while` + 流式 `doStreamOnce` |
| **模型数量** | 单模型，同时负责文本和工具调用 | 双模型：chatClient(同步+工具) + streamingClient(流式+文本) |
| **工具执行** | AI SDK 自动调用注册的 execute 回调 | 手工反射调用 ToolParser.execute() |
| **循环控制** | 基于 finishReason 语义判断 | 固定 30 轮计数器 |
| **流式中调工具** | 支持，fullStream 混合文本和工具事件 | 不支持，流式阶段不传 tools |
| **消息持久化** | 每步持久化到磁盘，下次从磁盘加载 | 仅内存维护，跨轮次丢失工具消息 |
| **参数验证** | Zod schema 验证 + 友好错误信息 | 反射映射，JSON 解析失败静默吞掉 |
| **editFile 匹配** | 9种级联匹配策略（模糊匹配） | 精确匹配（`String.contains`） |
| **循环检测** | Doom Loop（连续3次相同调用） | 无 |
| **工具名修复** | 大小写不敏感匹配 + invalid 兜底 | 找不到则返回"未知工具" |
| **输出截断** | 自动截断（50KB/30000字符） | 100KB 限制 |
| **上下文管理** | token 超 90% 自动压缩 | 无 |

---

## 十一、可借鉴的核心设计

### 11.1 单模型 + finishReason 驱动循环（最重要）

放弃双模型架构，使用单个模型同时处理文本生成和工具调用。循环退出基于模型的 `finishReason` 而非固定计数：
- `"tool-calls"` / `"unknown"` → 继续
- `"stop"` / `"length"` → 退出

### 11.2 流式过程中自动执行工具

让流式响应中的 tool_calls 在接收过程中就被执行，而不是等整个响应完成后再处理。这需要一个类似 AI SDK `fullStream` 的事件驱动机制。

### 11.3 editFile 的 9 种级联匹配策略

这是解决"LLM 无法精确匹配空格/缩进"问题的最佳方案：
1. 先尝试精确匹配
2. 匹配失败则逐步放宽条件（去空格、折叠空白、模糊锚点等）
3. 每种策略都是独立的 Replacer，易于扩展

### 11.4 Doom Loop 检测

检测连续 3 次完全相同的工具调用（相同工具名 + 相同参数），自动中断并提示用户。

### 11.5 消息持久化 + 完整历史

每步工具结果都持久化，下一轮从存储重新加载完整消息历史（包含 tool-call 和 tool-result）。确保 LLM 永远能看到之前的工具调用上下文。

### 11.6 参数验证的友好错误反馈

工具参数验证失败时返回明确的错误信息，告诉模型"参数不合法，请按照 schema 重写"，而不是静默失败。

### 11.7 工具名称修复

当模型返回不存在的工具名时，先尝试大小写不敏感匹配修复，还是找不到则通过 "invalid" 占位工具返回错误信息。