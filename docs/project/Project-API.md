# Project API

Project API 负责描述“平台如何识别、创建、打开、运行和关闭项目”。

## 核心接口

### `Project`
- 项目实例。
- 表示一个已经被识别并进入运行时的工程对象。
- 负责持有项目目录、任务容器、日志、变体、组件等运行态信息。

### `ProjectManager<T extends Project>`
- 项目类型管理器。
- 每一种项目类型都应有一个对应的 `ProjectManager`。
- 它负责：
- 识别项目目录
- 创建新项目对象
- 提供项目模板
- 管理项目文件规则
- 加载、删除、备份项目

### `ProjectFramework`
- 所有项目管理器的顶层调度者。
- 它负责：
- 注册和查找 `ProjectManager`
- 识别活动项目
- 管理项目预览列表
- 提供项目创建方式
- 管理项目状态

### `ProjectPreview`
- 项目列表中的轻量预览对象。
- 只用于展示、排序、选择和初步识别。

## 打开项目的典型链路

1. 用户从主界面选择项目预览。
2. `ProjectFramework` 根据预览或目录识别 `ProjectManager`。
3. `ProjectManager.newProject()` 创建项目实例。
4. `ProjectManager.load(project, presentation)` 执行加载逻辑。
5. 宿主把当前项目和项目管理器写入运行时上下文。
6. `Domain` 打开工作台，工具页与窗口系统接管后续交互。

## `Project` 的职责

`Project` 不是简单的“目录包装类”，它通常还承担：

- 管理项目缓存目录与构建目录
- 提供相对路径解析
- 持有 `TaskContainer` 与 `TaskExecutor`
- 持有 `Logger`
- 保存运行变体
- 集成项目组件

因此，`Project` 更像“工程运行对象”，而不是“工程元数据对象”。

## `ProjectManager` 的职责边界

`ProjectManager` 需要关注：

- 某种项目长什么样
- 如何识别该项目
- 如何加载该项目
- 该项目支持哪些模板
- 该项目使用什么文件树规则
- 该项目需要注册哪些项目级服务

`ProjectManager` 不应承担：

- 编辑器通用逻辑
- 宿主页面布局
- 与所有项目无关的通用服务

## 项目级 Service

一个 `ProjectManager` 往往会拥有自己的服务集成能力，最典型的是：

- 项目级 `LanguageManager`
- 文件扩展规则
- 文件菜单
- 组件工厂
- 工具链

这意味着“某种项目类型”本身就可能改变平台在该项目内的行为。

## 项目创建方式

项目创建方式由 `ProjectFramework` 统一管理，例如：

- 直接创建项目
- 从目录打开项目
- 从 Git 克隆项目

创建方式不等于项目类型。一个创建方式可能最终产出多种不同类型的项目。

## 项目识别

项目识别通常有两层：

### 第一层：读取 `project.json`
- 如果目录中存在项目描述文件，则优先按显式类型识别。

### 第二层：项目管理器自行判断
- 如果没有标准描述文件，则由各个 `ProjectManager.isProjectDir()` 进行识别。

## 项目状态

宿主内部通常会维护项目状态，例如：

- `CLOSED`
- `OPENED`
- `LOADING`
- `ACTIVE`

这些状态用于避免在项目尚未完全加载时误触发某些操作。

## 项目文件相关 API

项目系统还会和以下能力配合：

### `ProjectFileExtender`
- 文件类型扩展与打开方式规则。

### `ProjectStructureService`
- 项目结构页和文件树相关能力。

### `FileMenuService`
- 文件级菜单能力。

## 项目组件

项目支持组件化集成，典型组件包括：

- 运行配置
- 构建任务
- 版本控制配置
- 项目首次打开标记

对于复杂项目类型，推荐把“附属能力”放到组件里，而不是全部压进 `Project` 子类。

## 运行与构建

项目运行通常通过组件中的 `RunManager` 和 `RunConfiguration` 完成：

1. 项目提供一组运行配置。
2. 宿主选择活动运行配置。
3. 运行前保存窗口和文档。
4. 执行具体构建或运行逻辑。

## 设计建议

- 项目规则尽量收敛在 `ProjectManager` 和项目组件内。
- 通用能力放在框架层或插件层复用。
- 项目类型越专用，越应该通过项目级 Service 隔离行为。

## 与其他 API 的关系

- 项目内语言能力：看 [Language API](Language-API.md)
- 项目内文件抽象：看 [VirtualFileSystem API](VirtualFileSystem-API.md)
- 项目类型如何通过插件接入：看 [Extension API](Extension-API.md)
