# API 00：公开 API 总览

## 1. API 分层怎么理解

插件开发常用 API 可以分成四组：

1. 平台入口 API
2. 插件运行时 API
3. 工程与语言 API
4. 界面与文件 API

## 2. 平台入口 API

这组 API 用于拿到框架、Service、Data、当前项目和常见平台能力。

核心对象：

- `Platform`
- `ContextFramework`
- `ServiceKeys`
- `ProjectFramework`

适合场景：

- 在入口类或运行时代码中获取平台能力
- 调用命令、打开文件选择器、打开浏览器
- 获取当前项目或当前 Activity
- 获取全局 Service

## 3. 插件运行时 API

这组 API 负责定义“插件是什么、如何被宿主识别、如何参与生命周期”。

核心对象：

- `program.json`
- `ProgramDescriptor`
- `DvmPlugin`
- `PluginApplication`
- `AndroidPlugin`
- `DvmPluginDescriptor`

适合场景：

- 编写插件入口类
- 获取插件资源与插件包信息
- 处理安装、启用、停用、卸载生命周期

## 4. 工程与语言 API

这组 API 是插件开发里最常用的一组。

核心对象：

- `ProjectManager`
- `ProjectFramework`
- `LanguageFactory`
- `LanguageEngine`
- `DefaultLanguageEngine`
- `LanguageContext`

适合场景：

- 新工程类型
- 工程模板和创建入口
- 语言关联
- 代码补全、诊断、悬停、定义跳转、重命名

## 5. 界面与文件 API

这组 API 负责工作台界面和文件抽象。

核心对象：

- `ToolPageFactory`
- `ToolPage`
- `WindowFactory`
- `Window`
- `VirtualFile`
- `VirtualFileSystem`
- `VirtualFileSystems`

适合场景：

- 侧边工具页、底部工具页
- 自定义文件窗口、预览窗口
- 处理不一定对应本地 `File` 的文件对象

## 6. 扩展点和 API 的关系

点位负责“把能力挂到宿主”，API 负责“定义能力怎么写”。

例如：

- `project.manager` 对应 `ProjectManager`
- `project.language` 对应 `LanguageFactory`
- `project.language.engine` 对应 `LanguageEngine`
- `domain.toolPageFactory` 对应 `ToolPageFactory`
- `domain.windowFactory` 对应 `WindowFactory`
- `platform.service` 对应 Service 接口和实现类

## 7. 常见查阅路径

### 只想拿平台能力

看：

- [API 01：`Platform` / `Framework` / `Service`](./01-platform-framework-and-service-api.md)

### 想理解插件生命周期

看：

- [API 02：`Program` / `AndroidPlugin` / `Extension`](./02-program-android-plugin-and-extension-api.md)

### 想开发工程、语言、界面能力

看：

- [API 03：`Project` / `Language` / `Domain` / `VFS`](./03-project-language-domain-and-vfs-api.md)

## 8. 推荐使用方式

- 平台能力优先通过 `Platform` 获取
- 静态能力优先通过 point 注册
- 动态装配放到 `AndroidPlugin`
- 工程、语言、界面能力分别落到对应 API，不混在一起
