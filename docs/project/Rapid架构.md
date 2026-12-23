# Rapid 架构

Rapid 是 Mobile-IPE 的运行时内核。它不是单纯的“工具包”，而是一个负责管理数据、服务、动作、事件、框架和扩展点的全局平台对象。

## 核心对象

Rapid 架构的核心对象有三个：

- `Rapid`：全局唯一运行时容器。
- `Platform`：静态门面，给业务代码提供统一访问入口。
- `Framework`：按能力域划分的功能边界。

这三者的关系是：

- `Rapid` 负责真正存储和分发能力。
- `Platform` 负责把 `Rapid` 包装成稳定 API。
- `Framework` 负责把不同能力域拆开，避免宿主逻辑无限膨胀。

## 四大 Framework

宿主启动时会注册四个 Framework：

### `CommonFramework`
- 权限、主题、设置、命令、启动逻辑、搜索、输入、超链接、通知等公共能力。

### `ProjectFramework`
- 项目列表、项目识别、项目打开、项目创建、项目服务、语言服务、工具链、文件扩展等。

### `DomainFramework`
- 代码工作台、窗口管理、工具页、编辑器菜单、主题、Domain 页面服务等。

### `ProgramFramework`
- 插件程序的扫描、安装、加载、激活、打开页面与管理入口。

## 五类运行时元素

Rapid 在实践中可以从五类元素理解：

### `Data`
- 用于保存应用级共享状态。
- 例如当前 `Activity`、当前项目、当前项目管理器、通知对象、日志对象。

### `Service`
- 用于提供稳定的、可被反复调用的功能。
- 例如 `LanguageManager`、`WindowService`、`ProgramService`、`SettingsService`。

### `Action`
- 用于表达离散操作。
- 例如检查更新、打开项目、打开构建日志、启动插件页面。

### `Event`
- 用于广播和订阅。
- 例如项目生命周期、窗口事件、文件事件。

### `Framework`
- 用于管理能力域边界。
- Framework 不直接替代 Service，而是组织和隔离 Service、Action、Event、Data。

## `Rapid` 与 `Platform`

`Rapid` 提供底层能力：

- 注册和查找 Framework。
- 注册和查找 Service。
- 分发 Action。
- 分发 Event。
- 存取 Data。
- 管理通知与共享配置。

`Platform` 提供上层入口：

- `getFramework()`
- `getService(key)`
- `getData(key)`
- `getProjectFramework()`
- `getSystemPath()`
- `getNotificationManager()`

业务代码一般优先依赖 `Platform`，而不是直接引用 `Rapid`。

## 项目级与全局级能力

Rapid 的一个关键设计是“全局能力”和“项目级能力”并存。

最典型的是语言系统：

- 全局 `LanguageManager` 注册宿主层和默认层的语言能力。
- 项目管理器内部也有自己的 `LanguageManager`。
- `GlobalLanguageManager` 会优先查询当前活动项目的语言能力，再回退到全局能力。

这使平台可以同时支持：

- 全局通用语言。
- 特定项目类型的专有语言。
- 同名能力的项目级覆盖。

## 扩展点体系

Rapid 不是只支持“写死注册”。它有完整的 ExtensionPoint 体系。

默认扩展点在宿主启动时统一注册，主要覆盖：

- 通用 Service 与设置扩展
- 菜单与工具页扩展
- 项目管理器与项目模板扩展
- 语言工厂、语言引擎、操作符扩展
- 文件打开方式扩展
- 工具链扩展

插件被激活后，可以通过扩展点把自身能力挂入宿主，而不是要求宿主写专门适配代码。

## Program 与 Extension 的关系

需要区分两个概念：

### `Program`
- 是可被扫描、安装、加载、激活的插件程序单元。
- 解决“插件如何存在和被运行”的问题。

### `Extension`
- 是插件把能力挂入平台的具体方式。
- 解决“插件加载后如何影响宿主”的问题。

简单说：

- `Program` 负责装载。
- `Extension` 负责接入。

## VFS 的架构地位

Rapid 中的许多模块都不直接依赖 `java.io.File`，而依赖 `VirtualFile`。

这带来几个直接好处：

- 可以统一处理本地文件、压缩包、Jar、文本虚拟文件、Android Uri 等资源。
- 语言引擎、项目树、编辑器、窗口系统可以共享同一套文件抽象。
- 插件扩展无需假设所有内容都来自本地磁盘。

## 宿主如何装配 Rapid

宿主的装配顺序基本固定：

1. 设置系统路径。
2. 注入 Application Context。
3. 注册四大 Framework。
4. 注册默认扩展点。
5. 初始化内置插件与默认能力。
6. 初始化主题、通知、WebView 等系统能力。

## 架构上的优点

- 宿主和业务能力解耦。
- 插件能力可增量接入。
- 项目系统和语言系统支持按类型隔离。
- VFS 统一了文件来源。
- Domain 层把页面 UI 和底层能力连接起来。

## 架构上的代价

- 全局 `Rapid` 很强大，滥用容易产生隐式耦合。
- 过度使用 `Data` 会让上下文边界变模糊。
- 项目级能力与全局能力并存时，需要明确优先级和覆盖关系。
- 插件既可以通过扩展点接入，也可能通过宿主直接注册默认能力，长期看需要控制一致性。

## 继续阅读

- 模块职责：看 [模块清单](模块清单.md)
- 项目系统：看 [Project API](Project-API.md)
- 语言系统：看 [Language API](Language-API.md)
- 扩展系统：看 [Extension API](Extension-API.md)
- 插件系统：看 [Program API](Program-API.md)
