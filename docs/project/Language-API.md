# Language API

Language API 负责描述“编辑器如何知道一个文件是什么语言，以及如何为这个语言提供补全、诊断、跳转和其他智能能力”。

## 核心接口

### `Language`
- 编辑器使用的语言对象。
- 主要表达语言身份与编辑器绑定关系。

### `LanguageFactory`
- 根据语言 ID 或文件扩展名创建 `Language`。
- 是语言接入的第一入口。

### `LanguageManager`
- 语言注册中心。
- 负责管理：
- `LanguageFactory`
- `LanguageEngine`
- `OperatorProvider`

### `LanguageEngine`
- 语言能力聚合器。
- 每一个引擎可以挂接多个 Provider。

### `LanguageContext`
- 语言运行上下文。
- 负责项目打开关闭、文档内容同步、工作区文件变化等环境管理。

## `LanguageManager` 的双层结构

这套项目中的语言管理不是单层的，而是：

- 全局 `LanguageManager`
- 项目级 `LanguageManager`

`GlobalLanguageManager` 的行为是：

1. 优先从当前活动项目的 `LanguageManager` 查找语言能力。
2. 找不到时再回退到全局 `LanguageManager`。

这样做的目的，是允许项目类型提供自己的专用语言能力，而不污染所有项目。

## `LanguageEngine` 的职责

`LanguageEngine` 不是单个能力，而是一个聚合点。常见挂接能力包括：

- CompletionProvider
- DefinitionProvider
- LintProvider
- FormattingProvider
- HighlightProvider
- HoverProvider
- ReferenceProvider
- RenameProvider
- SignatureProvider
- SymbolProvider
- RefactorProvider
- SourceGeneratingProvider

并不是每个语言都要实现全部 Provider。

## `LanguageContext` 的职责

`LanguageContext` 是语言系统和项目运行时之间的桥梁，主要负责：

- 打开项目时初始化语言上下文
- 关闭项目时释放上下文
- 同步编辑器中的动态内容
- 接收文档保存、关闭、重命名、删除等事件
- 接收工作区文件变化

很多语言问题都不是出在 Provider 本身，而是出在 Context 生命周期和文档同步上。

## 编辑器中的典型调用链

1. `BodyPartial` 根据文件扩展名找到 `LanguageFactory`。
2. 工厂创建对应 `Language` 并绑定到编辑器。
3. `CodeEditorDriver` 监听编辑器事件。
4. `CodeEditorDriver` 把请求交给 `LanguageEngineDriver`。
5. `LanguageEngineDriver` 根据当前语言找到 `LanguageEngine`。
6. `LanguageEngine` 调用具体 Provider。
7. Provider 在需要时通过 `LanguageContext` 获取动态文本或项目上下文。

## Completion 与 Lint 的触发模式

在当前架构下，补全和诊断通常遵循：

### Completion
- 用户输入或主动触发补全
- 编辑器采集当前文档、光标位置、触发字符、局部词片段
- 调用 `CompletionProvider`

### Lint
- 文本变更完成后触发
- 调用 `LintProvider`
- 将诊断结果回传给编辑器显示

## `OperatorProvider`

`OperatorProvider` 虽然不属于 `LanguageEngine`，但和语言体验密切相关。

它负责：

- 提供编辑器符号栏中的字符
- 定义点击符号时的行为

这使语言除了“智能能力”之外，还可以定制输入体验。

## 语言接入的最小步骤

### 仅支持识别与基础编辑
1. 实现 `LanguageFactory`
2. 注册工厂

### 支持智能能力
1. 实现 `LanguageEngine`
2. 挂接所需 Provider
3. 如有需要，实现 `LanguageContext`
4. 注册引擎

### 支持符号栏
1. 实现 `OperatorProvider`
2. 注册符号栏提供者

## 设计建议

- 把“文档同步”和“项目生命周期”放到 `LanguageContext` 处理。
- 把单项语言能力放在独立 Provider 中。
- 不要把所有逻辑塞进 `LanguageEngine`。
- 项目专用语言能力优先注册到项目级 `LanguageManager`。

## 常见风险

- `LanguageContext` 生命周期不清晰导致空值或状态污染。
- 编辑器变更未同步到动态文本，导致补全和诊断基于旧内容工作。
- Provider 直接依赖活动项目，而没有处理项目为空或切换的场景。

## 相关文档

- 项目上下文来自哪里：看 [Project API](Project-API.md)
- 文件对象从哪里来：看 [VirtualFileSystem API](VirtualFileSystem-API.md)
- 语言如何被插件注册：看 [Extension API](Extension-API.md)
