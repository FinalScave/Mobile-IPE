# 官方能力组合：QiStudio

## 1. 先说明边界

仓库里并不存在一个名为 `QiStudio` 的独立 `Product-Plugin` 模块。  
这里的 “QiStudio” 更准确地说是：

- `Product-IPE` 的 `studio` product flavor
- 宿主在启动时装配的一组默认能力
- `Product-Plugin:Java` 为主的官方插件集合

也就是说，QiStudio 不是一个单一插件，而是一种“产品形态 + 默认插件组合”。

## 2. 它是如何装配出来的

`Product-IPE/build.gradle` 定义了两个主 flavor：

- `studio`
- `tiecode`

其中 `studio` flavor：

- `applicationId` 是 `com.qiplat.studio`
- 额外依赖 `Product-Plugin:Java`
- 共享宿主和大部分通用插件

宿主启动时，`App` 会完成三件事：

- 注册 `Common / Project / Domain / Program` 四个 framework
- 调用 `DefaultPlugins.assemble()` 注入宿主默认能力
- 调用 `ProgramService` 扫描和激活内置/内部/第三方 Program

因此 QiStudio 的能力来源分成三层：

1. `Product-IPE` 自己实现的宿主框架与页面系统
2. `DefaultPlugins.assemble()` 直接注册的默认能力
3. `Product-Plugin` 中按 Program 方式加载的插件

## 3. QiStudio 的核心组成

### 3.1 宿主默认能力

`DefaultPlugins.assemble()` 直接向全局框架注册了多类基础能力：

- 文件打开选项：
  - Markdown 预览
  - 图片预览
  - 音频预览
  - APK 安装/查看
- WindowFactory：
  - Markdown window
  - Photo window
  - Music window
  - APK viewer window
- 基础语言：
  - XML
  - JSON
  - CSML
  - `.gitignore`
  - `.properties`
  - Markdown
- 语言增强：
  - XML operator provider
  - Markdown operator provider
- UI 主题扩展：
  - Markdown 颜色配置组
- 工程与工具页：
  - Git tool page
  - Git 菜单动作
  - Clone Git 工程创建入口

这意味着即使不看 `Java` 插件，QiStudio 本身就已经具备了：

- 通用文本/配置文件编辑
- 文档和媒体预览
- Git 基础工作流
- APK 文件查看与安装

### 3.2 Java 插件

`studio` flavor 额外依赖 `Product-Plugin:Java`，这是 QiStudio 的主工程能力来源。

`Java` 插件的职责主要有三块：

- Java/Kotlin/Groovy 语言支持
- Java/Android 项目类型支持
- Java 相关 UI、文件图标、拼写词典与结构页支持

其插件入口是 `studio.java.JavaPluginApplication`，主要负责：

- 注册拼写词典
- 在 UI 可见后补充文件图标：
  - `.kt`
  - `.gradle`
  - `.pro`

## 4. QiStudio 的项目体系

QiStudio 的代码工程能力主要由 `JavaProjectManager` 体系提供。

### 4.1 `JavaProjectManager`

这是 Java 系列项目管理器的公共基类，主要负责：

- 使用 `JavaProjectFileManager`
- 注册默认可打开文件：
  - `java`
  - `kt`
  - `gradle`
  - `pro`
- 注册 `jar` 展开能力
- 注册类文件创建能力
- 注册语言工厂：
  - Java
  - Class
  - Kotlin
  - Groovy
- 注册 `JavaLanguageEngine`
- 注册 `JavaOperatorProvider`
- 在加载项目时检查 Android SDK，并触发项目同步

它体现了 Rapid 中典型的 `ProjectManager` 用法：

- 文件行为由 `ProjectFileManager` 负责
- 语言能力由 `LanguageManager` 负责
- 项目加载时负责工具链检查和同步

### 4.2 `AndroidProjectManager`

这是 QiStudio 中最重要的官方项目类型之一，负责标准 Android 工程。

它在 `JavaProjectManager` 的基础上继续补充：

- 默认模板：
  - `DefaultAndroidTemplate`
  - `AndroidXAndroidTemplate`
- 文件创建选项：
  - module
  - 普通 Activity
  - AppCompat Activity
- 项目识别逻辑：
  - 根目录存在 `settings.gradle`
  - 根目录存在 `build.gradle`
  - `build.gradle` 内容包含 `com.android`

因此 QiStudio 的 Android 工程支持，本质上是：

- `ProjectManager` 负责工程识别、模板、创建、同步
- `LanguageManager` 负责 Java/Kotlin/Groovy 语言能力
- `ToolchainService` 负责 Android SDK 等工具链

### 4.3 其他 Java 系列项目

`Java` 插件还包含其他项目类型与结构页能力，例如：

- Java console 项目
- Android 项目依赖结构页

这些能力通过相同的模式挂进宿主：

- 新建 `ProjectManager`
- 注册模板与创建选项
- 为结构页/工具页提供 `ToolPageFactory`

## 5. QiStudio 的语言支持模型

QiStudio 并不是“语言写死在编辑器里”，而是通过 `Language API` 接入。

以 Java 体系为例，主链路是：

1. `JavaProjectManager` 注册 `LanguageFactory`
2. `JavaProjectManager` 注册 `JavaLanguageEngine`
3. 编辑器通过 `LanguageEngineDriver` 调用 engine 的 provider
4. provider 返回补全、跳转、诊断等结果

QiStudio 默认还通过宿主装配提供了通用语言：

- XML
- Markdown
- JSON
- Properties
- Gitignore

因此 QiStudio 的语言能力来源有两种：

- 宿主直接注册的全局语言
- 特定项目管理器注册的项目级语言

## 6. QiStudio 的窗口、页面与文件体验

QiStudio 的“体验层”不是靠 `ProjectManager` 单独完成的，而是靠 `Domain` 体系承接。

主要包含三类对象：

- `OpeningOption`
  - 决定某类文件应该怎样打开
- `WindowFactory`
  - 决定内容区域具体渲染成什么 window
- `ToolPageFactory`
  - 决定侧边栏、底部栏出现什么工具页

QiStudio 默认已经接入：

- Markdown 预览 window
- 图片预览 window
- 音频预览 window
- APK 查看 window
- Git 工具页

所以 QiStudio 的“插件感”其实来自：

- 文件类型识别
- 打开方式扩展
- WindowFactory
- ToolPageFactory
- 菜单动作

## 7. QiStudio 与 Program 体系的关系

QiStudio 并不只依赖编译期模块依赖。它还会通过 `ProgramService` 扫描插件目录，加载：

- 内置插件
- 内部插件
- 第三方插件

`DefaultPlugins.installInternalPlugins()` 会把宿主资产中的内部插件安装到插件目录。  
这让 QiStudio 同时具备两种扩展方式：

- 编译期静态集成
- 运行时 Program 动态加载

这是 IPE 项目比较重要的设计点：

- 稳定核心能力放在宿主和编译期模块
- 可替换或可分发能力放在 Program 插件

## 8. 如何理解 QiStudio 的职责

从代码结构看，QiStudio 的职责不是发明一套新框架，而是把 Rapid 提供的这些能力组合成一个偏通用的 IDE 产品：

- `Project API`：承载 Android/Java 工程
- `Language API`：承载 Java/Kotlin/Groovy/XML/Markdown 等语言
- `Domain API`：承载窗口、工具页、编辑器体验
- `Program API`：承载内部/第三方插件分发
- `VFS API`：承载统一文件访问

因此 QiStudio 可以理解为：

- 一个基于 Rapid 的“官方通用 IDE 产品形态”
- 一个以 Java/Android 为核心能力的默认能力集合

## 9. 对二次开发的启示

如果你要基于 QiStudio 继续扩展，通常有三种正确入口：

### 9.1 扩展工程类型

适合新语言或新工程模型：

- 新建 `ProjectManager`
- 注册模板、创建选项、文件管理器
- 注册项目级 `LanguageFactory / LanguageEngine`

### 9.2 扩展编辑体验

适合补全、lint、跳转、代码动作：

- 扩展 `LanguageEngine`
- 或注册 operator provider、菜单动作、结构页

### 9.3 扩展 UI 与工具能力

适合预览器、面板、工具页、菜单：

- 注册 `OpeningOption`
- 注册 `WindowFactory`
- 注册 `ToolPageFactory`
- 注册 domain menu action

## 10. 结论

QiStudio 的本质不是单一插件，而是一个由宿主、默认能力装配和 Java 官方插件共同组成的产品层方案。  
理解 QiStudio，关键不是去找一个 `QiStudioPlugin` 类，而是要看清楚：

- `studio` flavor 决定产品身份
- `DefaultPlugins` 决定默认能力
- `Java` 插件决定主工程能力
- `Domain / Project / Language / Program` 四套 API 共同决定最终 IDE 体验
