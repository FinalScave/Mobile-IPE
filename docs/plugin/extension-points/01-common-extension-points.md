# 扩展点：common 类

这一组 point 面向全局平台能力，通常作用范围较大，适合做全局 Service、主题、命令、图标、搜索和系统级事件。

## 通用说明

- 这一组 point 大多不依赖工程类型
- 只有部分事件类 point 支持 `scope`
- `class` 字段一般填写实现类或入口类的完整类名

## `platform.theme.app`

- 作用：注册应用主题
- 典型实现：`AppTheme`，常见做法是继承 `BaseAppTheme`
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "platform.theme.app",
  "class": "demo.plugin.theme.DemoAppTheme"
}
```

适合场景：

- 提供新的应用主题
- 覆盖应用层配色和主题资源

## `platform.command`

- 作用：注册平台命令
- 典型实现：命令类或命令接口实现类
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "platform.command",
  "class": "demo.plugin.command.DemoCommand"
}
```

适合场景：

- 供菜单、快捷入口、运行时逻辑统一调用
- 配合 `Platform.executeCommand(...)` 使用

## `platform.dataBean`

- 作用：注册可供平台使用的数据对象
- 典型实现：普通数据类
- 必填字段：`class`
- 可选字段：`name`、`attributes`
- 支持 `scope`：否

```json
{
  "point": "platform.dataBean",
  "class": "demo.plugin.bean.DemoBean",
  "name": "demoBean",
  "attributes": {
    "enabled": true,
    "group": "demo"
  }
}
```

适合场景：

- 注入简单配置对象
- 向平台或其它能力提供数据对象

## `platform.hyperLinkInterceptor`

- 作用：注册超链接拦截器
- 典型实现：`HyperLinkInterceptor`
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "platform.hyperLinkInterceptor",
  "class": "demo.plugin.link.DemoHyperLinkInterceptor"
}
```

适合场景：

- 拦截编辑器或界面中的链接
- 自定义 URL、Uri、文件跳转处理

## `platform.icon`

- 作用：注册图标、文件类型图标或具名图标
- 典型实现：纯配置 point，无需实现接口
- 必填字段：通常至少需要 `path`
- 可选字段：`key`、`fileType`、`fileTypes`
- 支持 `scope`：否

```json
{
  "point": "platform.icon",
  "fileTypes": "demo,dml",
  "path": "icons/file_demo.png"
}
```

```json
{
  "point": "platform.icon",
  "key": "demo.run",
  "path": "icons/run_demo.png"
}
```

适合场景：

- 为文件后缀提供图标
- 为菜单、动作或功能提供具名图标

## `platform.intentLaunchHandler`

- 作用：注册外部启动处理器
- 典型实现：`IntentLaunchHandler`
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "platform.intentLaunchHandler",
  "class": "demo.plugin.intent.DemoIntentLaunchHandler"
}
```

适合场景：

- 处理外部 Intent 打开插件能力
- 处理宿主与外部应用之间的桥接

## `platform.event.logReceiver`

- 作用：注册日志接收事件
- 典型实现：`LogReceiverEvent`
- 必填字段：`class`
- 可选字段：`scope`
- 支持 `scope`：是

```json
{
  "point": "platform.event.logReceiver",
  "class": "demo.plugin.event.DemoLogReceiverEvent",
  "scope": {
    "unit": "global"
  }
}
```

适合场景：

- 监听日志流
- 将日志路由到插件侧能力

## `platform.searchEngine`

- 作用：注册搜索引擎
- 典型实现：`SearchEngine`
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "platform.searchEngine",
  "class": "demo.plugin.search.DemoSearchEngine"
}
```

适合场景：

- 提供新的搜索来源
- 扩展全局搜索或项目搜索能力

## `platform.service`

- 作用：注册全局 Service
- 典型实现：Service 接口和实现类
- 必填字段：`class`、`implClass`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "platform.service",
  "class": "demo.plugin.api.DemoService",
  "implClass": "demo.plugin.service.DemoServiceImpl"
}
```

适合场景：

- 向整个宿主公开一个可复用能力
- 让多个菜单、页面、窗口共享同一服务对象

## `platform.settingsBuilder`

- 作用：注册设置项构建器
- 典型实现：`SettingsBuilder`，常见做法是继承 `BaseSettingsBuilder`
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "platform.settingsBuilder",
  "class": "demo.plugin.setting.DemoSettingsBuilder"
}
```

适合场景：

- 在宿主设置界面加入插件设置项
- 为插件提供可视化配置入口

## `platform.event.systemReceiver`

- 作用：注册系统广播接收事件
- 典型实现：`SystemReceiverEvent`
- 必填字段：`class`
- 可选字段：`scope`
- 支持 `scope`：是

```json
{
  "point": "platform.event.systemReceiver",
  "class": "demo.plugin.event.DemoSystemReceiverEvent",
  "scope": {
    "unit": "global"
  }
}
```

适合场景：

- 监听系统级广播
- 响应宿主外部环境变化

## `scope` 写法

全局作用域：

```json
"scope": {
  "unit": "global"
}
```

如果某个 common point 明确支持按项目范围生效，也可以使用：

```json
"scope": {
  "unit": "project",
  "identifier": "demo.project"
}
```

## 常见错误

- 在 `platform.service` 中把实现类和接口类写反
- `platform.icon` 只写 `fileTypes` 不写 `path`
- 事件类 point 使用了错误的 `scope` 结构
- 把项目相关能力误注册到 common point
