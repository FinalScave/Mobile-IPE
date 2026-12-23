# 官方主插件：Tiecode

## 1. 定位

Tiecode 是这套仓库里真正意义上的“主插件体系”。  
与 QiStudio 不同，Tiecode 不是单纯 flavor 名称，而是由多个插件模块组成的一整套产品能力。

在 `Product-IPE/build.gradle` 中，`tiecode` flavor 额外依赖：

- `Product-Plugin:Tiecode:Tiecode-Main`
- `Product-Plugin:AndroJs`

另外仓库里还存在 Tiecode 相关模块：

- `Tiecode-Main`
- `Tiecode-Tutorial`
- `Tiecode-Maven`
- 可选的 `Tiecode-Compiler`

其中真正承载 Tiecode 项目类型、语言、工具链和编辑体验的是 `Tiecode-Main`。

## 2. Tiecode 的整体结构

Tiecode 的设计可以拆成四层：

1. 项目层
   - 定义 Tiecode 工程类型
   - 管理模板、文件、备份、初始化
2. 语言层
   - 定义 `TiecodeLanguage`
   - 提供 completion / lint / definition / hover / rename / signature
3. 工具链层
   - 负责 Tiecode SDK 安装、基础库检查、项目初始化
4. 编辑器与 UI 层
   - 提供菜单动作、窗口事件、设计/生成类能力

## 3. Tiecode 的项目管理体系

### 3.1 `TiecodeProjectManager`

`TiecodeProjectManager` 是 Tiecode 所有项目类型的公共基类，也是 Tiecode 体系最关键的类之一。

它在构造阶段完成了大量装配：

- 使用 `TiecodeProjectFileManager`
- 启用 `project.json` 过滤
- 添加项目文件过滤器
- 添加库目录过滤器
- 注册默认可打开文件：
  - `t`
  - `java`
  - `c`
  - `cpp`
  - `cxx`
  - `h`
  - `hpp`
- 注册类文件创建能力
- 注册 `t` 文件展开能力
- 注册语言工厂：
  - `TiecodeLanguageFactory`
  - `TLYLanguageFactory`
- 注册 `TiecodeOperatorProvider`
- 创建并注册 `TiecodeLanguageEngine`
- 根据设置决定是否启用实时 lint

这说明 Tiecode 的架构核心不是“编辑器直接认识 Tiecode”，而是：

- 项目管理器负责把 Tiecode 语言系统挂到项目上
- 语言引擎负责真正的代码智能

### 3.2 项目加载

`TiecodeProjectManager.load()` 在项目打开时会先检查并初始化工具链：

- 通过 `ToolchainService` 获取 `TiecodeSdk`
- 如果 SDK 未安装，则先执行安装

这说明 Tiecode 项目是明显依赖工具链状态的。  
它不是纯文本项目，而是“项目模型 + SDK + 基础库”共同驱动的系统。

### 3.3 项目备份

`backup()` 会把项目目录压缩到公共备份目录，但会排除：

- `cache`
- `build`
- 基础库目录

这反映出 Tiecode 认为以下内容属于“可重建产物”：

- 构建缓存
- 构建输出
- 标准基础库

## 4. Tiecode 支持的项目类型

Tiecode 并不是单一工程模型，而是一套多项目类型体系。

### 4.1 Android 项目：`TiecodeAppProjectManager`

这是 Tiecode 最核心的项目类型。

它在基类之上继续做了这些事：

- 额外注册 `JavaLanguageFactory`
- 注册窗口类创建能力
- 注册多个默认模板
- 在加载时检查并初始化工程
- 通过 `project.json` 或 `src` 目录识别 Tiecode App 工程

这说明 Tiecode Android 项目是“自定义语言 + Java 混合工程”：

- 主语言是 Tiecode `t`
- 同时允许 Java 文件参与工程

### 4.2 HTML 项目：`TiecodeHtmlProjectManager`

这个项目类型面向网页工程。

其主要特征：

- 增加 `html / js / css / prm` 文件打开支持
- 增加页面类创建选项
- 提供默认模板
- 加载时补充网页工具链检查

这说明 Tiecode 并不局限于 Android，它试图把自身语言能力扩展到不同运行目标。

### 4.3 Linux 项目：`TiecodeLinuxProjectManager`

这个项目类型面向 Linux/控制台方向。

其主要特征：

- 注册 C/C++ 相关语言工厂：
  - `c`
  - `cpp`
  - `cxx`
  - `h`
  - `hpp`
- 提供 Linux 项目模板
- 以控制台应用类型暴露给宿主

这表明 Tiecode 的项目系统是“多后端、多目标”的设计，而不是只做安卓脚本。

## 5. Tiecode 的语言体系

### 5.1 `TiecodeLanguageFactory`

Tiecode 语言工厂很简单，但地位很重要：

- 语言 ID 对应 `TiecodeLanguage`
- 关联文件类型是 `t`

也就是说，`.t` 文件之所以能进入 Tiecode 语言链路，不是编辑器硬编码，而是 `LanguageFactory` 决定的。

### 5.2 `TiecodeLanguageEngine`

这是 Tiecode 的语言核心，它向 Rapid 的 `LanguageEngine` 提供多个 provider：

- completion
- definition
- hover
- rename
- signature help
- lint

同时它还提供：

- `setRealTimeLint(boolean)`：切换实时诊断
- `getExternalLintProvider()`：给外部事件或 UI 手动触发 lint

### 5.3 当前接入方式的关键特点

Tiecode 语言接入的关键特点有三个：

1. engine 由项目管理器创建并注册
2. 编辑器通过 Rapid 的 `LanguageEngineDriver` 统一调用 provider
3. 真正的 IDE 语义能力依赖 `TiecodeLanguageContext` 和底层 `ideService`

因此 Tiecode 的语言能力是否稳定，核心不在 UI，而在：

- `LanguageContext` 生命周期
- `ideService` 可用性
- provider 的空值/异常处理

## 6. Tiecode 的文件与编辑体验

Tiecode 对文件系统和编辑行为做了比通用语言更深的定制。

### 6.1 文件管理

`TiecodeProjectFileManager` 与多个过滤器共同决定：

- 项目树里什么文件显示
- 什么文件可以被当成可打开对象
- 什么目录需要特殊对待

### 6.2 文件创建与展开

Tiecode 提供了多类创建与展开能力，例如：

- 类文件创建
- 窗口类创建
- 页面类创建
- `t` 文件的 unit 展开

这类能力本质上属于 `ProjectFileManager` 范畴，不属于 `LanguageEngine`。

### 6.3 编辑器动作

Tiecode 插件里还存在明显依赖当前项目管理器和语言引擎的编辑器动作，例如：

- 添加事件
- 添加方法
- 布局设计
- 代码生成相关动作

这些动作通常会做两件事：

- 判断当前激活项目是否为 `TiecodeProjectManager`
- 通过 `LanguageManager` 找到 `TiecodeLanguageEngine` 与上下文

也就是说，Tiecode 的“编辑器智能操作”并不是孤立功能，而是：

- 项目管理器
- 语言引擎
- 当前活动工程

三者共同决定的。

## 7. Tiecode 的工具链与基础库

Tiecode 强依赖工具链与基础库，这一点和纯文本语言插件完全不同。

### 7.1 SDK

项目加载时会通过 `ToolchainService` 获取 `TiecodeSdk`。  
如果没有安装，会尝试自动安装。

### 7.2 基础库检查

项目初始化时会调用 `checkInitProject()`，主要负责：

- 迁移旧版类库目录命名
- 检查项目基础库是否需要更新

这说明 Tiecode 项目的正确运行不仅依赖源码，还依赖标准基础库版本。

### 7.3 多目标支持

从 `App / Html / Linux` 三种管理器可以看出，Tiecode SDK 并不是只支撑一个目标平台，而是统一承载多种项目模板和基础库体系。

## 8. Tiecode 与宿主、Program 的关系

Tiecode 既依赖 flavor，也依赖插件模块。

从产品角度看：

- `tiecode` flavor 决定应用标识、资源与默认依赖
- `Tiecode-Main` 决定项目与语言核心能力
- 其他 Tiecode 模块补充教程、Maven、编译器等外围能力

从运行时角度看：

- 宿主注册 framework
- Tiecode 项目管理器挂入 `ProjectFramework`
- Tiecode 语言引擎挂入 `LanguageManager`
- Tiecode 相关 Program 可以继续通过 Program 体系扩展

## 9. 如何基于 Tiecode 继续扩展

如果你要继续扩展 Tiecode，入口通常有四类。

### 9.1 新项目类型

例如再支持一个新运行目标：

- 继承 `TiecodeProjectManager`
- 注册模板
- 注册附加语言工厂
- 实现 `isProjectDir()`

### 9.2 新语言能力

例如补全、诊断、跳转增强：

- 扩展 `TiecodeLanguageEngine`
- 或替换/增强对应 provider
- 处理好 `LanguageContext` 生命周期

### 9.3 新文件能力

例如新建文件、展开目录、项目树过滤：

- 扩展 `ProjectFileManager`
- 增加 creation option / expansion case / filter

### 9.4 新编辑器动作

例如代码生成、结构化编辑、设计器：

- 新建 editor/domain menu action
- 通过当前项目管理器和语言引擎拿上下文

## 10. 总结

Tiecode 是一套完整的“项目系统 + 语言系统 + 工具链系统 + 编辑器系统”，不是单纯的语法高亮插件。  
理解 Tiecode，关键要抓住四个核心对象：

- `TiecodeProjectManager`
- `TiecodeLanguageEngine`
- `TiecodeLanguageContext`
- `TiecodeSdk`

它们分别对应：

- 项目装配
- 语言能力
- IDE 语义上下文
- 工具链与基础库

只要这四层理解清楚，Tiecode 的接入、问题排查和二次开发路径就会非常清晰。
