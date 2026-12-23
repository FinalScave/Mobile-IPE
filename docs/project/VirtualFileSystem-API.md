# VirtualFileSystem API

VirtualFileSystem API 负责统一平台中的文件抽象。它的目标是让编辑器、项目系统、语言系统和插件系统都不必假设“所有文件都来自本地磁盘”。

## 核心接口

### `VirtualFile`
- 平台中的统一文件对象。
- 提供名称、扩展名、路径、父子关系、读写流、删除、重命名、URI 转换等能力。

### `VirtualFileSystem`
- 某一种协议文件系统的抽象。
- 每个具体实现对应一个协议，例如 `file`、`zip`、`jar`、`text`。

### `VirtualFileSystems`
- 文件系统注册中心。
- 负责根据 URI 协议选择对应的 `VirtualFileSystem` 并创建 `VirtualFile`。

## 为什么需要 VFS

在这套项目里，文件来源可能很多：

- 本地存储文件
- Zip 包内资源
- Jar 包内资源
- 文本虚拟文件
- Android `content://` Uri
- DocumentFile

如果所有模块都直接依赖 `java.io.File`，那么：

- 很多来源无法统一处理
- 编辑器和语言系统要写很多分支
- 插件扩展会对文件来源产生强假设

VFS 的作用就是消除这些差异。

## 内置文件系统

当前平台默认会注册：

- `LocalVirtualFileSystem`
- `ZipVirtualFileSystem`
- `JarVirtualFileSystem`
- `TextVirtualFileSystem`

同时，`Platform` 初始化时还会追加：

- Android Uri 文件系统
- DocumentFile 文件系统

这使平台在 Android 环境下天然具备处理外部 Uri 和文档提供者内容的能力。

## 常见用法

### 从 URI 创建文件对象
- 通过 `VirtualFileSystems.getInstance().makeVirtualFile(uri)` 创建。

### 读取内容
- 通过 `openInputStream()`、`asBytes()` 或 `asString()`。

### 写入内容
- 通过 `openOutputStream()`。

### 在语言系统中使用
- `LanguageContext`
- Completion / Lint / Definition 等 Provider
- 文档位置与工作区文件变化

### 在项目系统中使用
- 项目树
- 文件打开
- 文件操作
- 窗口恢复

## URI 与协议

VFS 的关键不是路径字符串，而是协议：

- `file:`
- `zip:`
- `jar:`
- `text:`
- Android 特定的 `content:`

`VirtualFileSystems` 会根据协议名找到对应实现。协议名不合法时会抛出不支持异常。

## 设计建议

- 跨模块接口优先使用 `VirtualFile`，而不是 `File`。
- 如果某个能力确实只接受本地文件，应该在边界层完成转换，而不是把 `File` 泄露到语言或窗口系统中。
- 新增文件来源时，优先新增 `VirtualFileSystem` 实现，而不是在调用处到处写分支。

## 典型收益

- 编辑器可以处理来自不同来源的文档。
- 项目和插件可以统一恢复窗口状态。
- 语言服务无需关心底层文件是否来自本地目录。
- 插件可以更自然地支持压缩包、外部 URI 与虚拟资源。

## 与其他系统的关系

- 项目文件树和文件打开方式：看 [Project API](Project-API.md)
- 语言引擎中的文档与位置对象：看 [Language API](Language-API.md)
- 插件若提供新文件协议，也可能通过扩展方式接入：看 [Extension API](Extension-API.md)
