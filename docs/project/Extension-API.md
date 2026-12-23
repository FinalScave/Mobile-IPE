# Extension API

Extension API 负责解决一个核心问题：插件加载后，如何把自己的能力挂入平台，而不要求宿主手写每一个接入逻辑。

## 核心对象

### `ExtensionManager`
- 扩展点管理器。
- 负责注册扩展点，并按名称查找对应激活器。

### `ExtensionPoint`
- 平台定义的某一个扩展入口。
- 每个扩展点对应一个名字和一个激活器。

### `Activator`
- 扩展点的执行者。
- 负责把插件声明、配置或模型转换成真实注册动作。

## 扩展点的作用

扩展点的意义在于把“插件装载”和“能力接入”解耦：

- Program 系统负责把插件包扫描出来并激活。
- Extension 系统负责把插件中的能力挂进宿主。

如果没有扩展点，宿主就需要知道每个插件如何接入；这会让平台很快失去可维护性。

## 默认扩展点分类

当前平台默认扩展点大致分成三组：

### Common 组
- Service
- SettingsBuilder
- Command
- SearchEngine
- Icon
- IntentLaunchHandler
- HyperLinkInterceptor

### Domain 组
- DomainMenu
- DomainEditMenu
- EditorCodeMenu
- EditorTextMenu
- EditorTheme
- ToolPageFactory
- WindowEvent
- WindowFactory

### Project 组
- ProjectManager
- ProjectTemplate
- LanguageFactory
- LanguageEngine
- OperatorProvider
- FileMenu
- Toolchain
- PSObject 打开、创建、展开规则

## 注解

### `@ExtendBy`
- 用于说明某个类型或字段与哪些扩展点关联。

### `@AssembleBy`
- 用于说明某个接口应由哪个 Assembler 进行装配。

扩展注解的目的不是代替全部注册代码，而是帮助建立“接口与扩展入口”的显式关系。

## 激活方式

一个扩展通常会经过如下步骤：

1. 平台预先注册默认 `ExtensionPoint`。
2. 插件被 Program 系统加载与激活。
3. 插件中的扩展声明或模型被对应 `Activator` 读取。
4. `Activator` 调用宿主或框架层 API 完成实际注册。

最终结果表现为：

- 某个 Service 出现在服务表中
- 某个菜单动作出现在界面上
- 某个项目管理器可被识别
- 某个语言工厂或语言引擎开始生效

## 什么时候用扩展点

满足以下条件时优先用扩展点：

- 能力属于平台预期的标准接入类型
- 希望插件可独立安装和卸载
- 宿主不应该知道具体插件实现细节

## 什么时候不一定用扩展点

以下场景可能由宿主直接装配：

- 产品级默认能力
- 为所有用户固定启用的基础语言
- 与宿主 UI 强绑定的内置逻辑

例如宿主中的 `DefaultPlugins.assemble()` 就承担了一部分默认能力组装，而不是完全走插件声明。

## Extension 与 Service 的关系

常见用法是：

- 扩展点负责发现和激活
- Service 负责运行时调用

因此，扩展点更接近“注册机制”，Service 更接近“能力对象”。

## 设计建议

- 优先让插件通过扩展点贡献能力。
- 避免在插件激活时直接改宿主页面内部状态。
- 如果某类能力已经有成熟扩展点，不要新增一套并行接入方式。
- 宿主直接组装默认能力时，要在文档中说明这是产品策略而不是框架强制要求。

## 与其他系统的关系

- Program 负责插件装载：看 [Program API](Program-API.md)
- 项目与语言扩展是 Extension 的常见落点：看 [Project API](Project-API.md) 和 [Language API](Language-API.md)
