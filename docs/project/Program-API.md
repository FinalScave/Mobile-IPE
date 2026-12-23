# Program API

Program API 负责解决“插件如何作为一个可安装、可加载、可激活、可停用的程序单元运行”。

## 基本概念

### `Program`
- 插件程序接口。
- 本质上是一个带生命周期的可运行单元。

### `ProgramDescriptor`
- 程序描述对象。
- 至少描述程序目录等元信息。

### `ProgramWrapper`
- 程序包装对象。
- 把模型、描述信息和真正的 Program 实例绑定在一起，方便管理器统一处理。

### `ProgramManager`
- 程序装载总管理器。
- 负责扫描、安装、激活、停用和查找程序。

### `ProgramService`
- 宿主对外暴露的插件服务入口。
- 页面和宿主更常直接依赖它，而不是直接操作 `ProgramManager`。

## 程序引擎

Program 并不只有一种形态。当前平台支持多种 ProgramEngine，例如：

- JVM 插件
- Android 插件
- JSBridge
- LuaScript
- BeanShell

这意味着 Program 系统不是只加载单一格式插件，而是具备多种运行引擎的统一抽象。

## `ProgramManager` 的职责

`ProgramManager` 主要负责：

- 扫描程序目录
- 读取程序模型
- 根据 ProgramEngine 选择对应 `ProgramAgent`
- 安装程序
- 激活全部程序或单个程序
- 停用程序
- 在运行时查找程序实例

## `ProgramAgent`

`ProgramAgent` 是 Program 系统的关键中间层。

它负责：

- 根据 ProgramEngine 处理不同类型的程序
- 创建程序模型
- 包装程序
- 加载程序
- 激活程序
- 安装与卸载程序

可以把 `ProgramAgent` 理解为“某类程序格式的适配器”。

## 宿主侧 `ProgramService`

宿主不会直接把 `ProgramManager` 暴露给所有页面，而是通过 `ProgramService` 提供更稳定的上层 API，例如：

- 加载内置程序
- 加载内部程序
- 加载第三方程序
- 激活所有程序
- 安装程序
- 打开指定程序入口

## 插件生命周期

从宿主视角看，一个插件程序的大致生命周期是：

1. 安装或扫描出程序包。
2. 读取程序模型并创建 `ProgramWrapper`。
3. `load`
4. `activate`
5. 首个界面可见时触发 `onUiVisible`
6. 如需停用则执行 `deactivate`

## Android 插件

Android 插件使用 `AndroidPlugin` 作为宿主侧基类，它提供：

- 访问全局 `ContextFramework`
- 获取 Service
- 获取 Data

这说明 Android 插件本质上仍然运行在同一个 Rapid 运行时环境中，而不是完全隔离的应用沙箱。

## 内置、内部与第三方程序

当前宿主在启动时通常会按三类来源加载程序：

### 内置程序
- 编译进产品的默认程序能力。

### 内部程序
- 宿主随包或首次安装时释放到内部插件目录的程序。

### 第三方程序
- 用户后续安装的插件程序。

## Program 与 Extension 的分工

- Program 负责让插件“存在并运行”。
- Extension 负责让插件“把能力接入平台”。

一个插件可以被成功扫描和激活，但如果没有正确贡献扩展点，用户可能仍然看不到任何能力。

## 设计建议

- 新插件优先复用现有 ProgramEngine。
- 插件逻辑本身不要直接依赖宿主页面的具体实现。
- 插件提供平台能力时，优先使用扩展点与标准 Service。
- 需要宿主页面入口时，再通过菜单、工具页或 Action 接入。

## 继续阅读

- 扩展点接入：看 [Extension API](Extension-API.md)
- 项目与语言插件：看 [Project API](Project-API.md) 和 [Language API](Language-API.md)
- QiStudio 与 Tiecode 产品形态：看 [官方插件-QiStudio](官方插件-QiStudio.md) 和 [官方插件-Tiecode](官方插件-Tiecode.md)
