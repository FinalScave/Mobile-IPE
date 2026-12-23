# 扩展点：domain 类

这一组 point 用于扩展工作台、工具页、窗口、编辑器菜单和主题系统。

## 通用说明

- `domain.*` point 主要面向工作台交互层
- 菜单、ToolPage、Window 都属于这一层
- 少量点位虽然归在本章说明，但 point 名称以 `platform.*` 开头，例如编辑器主题和颜色配置

## `domain.menu.edit`

- 作用：注册工作台编辑菜单项
- 典型实现：`DomainEditMenuAction`
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "domain.menu.edit",
  "class": "demo.plugin.menu.DemoEditMenuAction"
}
```

适合场景：

- 为工作台编辑区增加通用操作
- 放置和当前工作区状态相关的动作

## `domain.menu`

- 作用：注册工作台主菜单项
- 典型实现：`DomainMenuAction`
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "domain.menu",
  "class": "demo.plugin.menu.DemoDomainMenuAction"
}
```

适合场景：

- 增加顶层工作台菜单动作
- 提供面向整个工作区的插件入口

## `domain.menu.editor.code`

- 作用：注册代码编辑器菜单项
- 典型实现：代码编辑器菜单动作类
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "domain.menu.editor.code",
  "class": "demo.plugin.menu.DemoCodeMenuAction"
}
```

适合场景：

- 对代码编辑器选区或光标位置增加操作
- 接入补全、重构、生成代码之类动作

## `platform.editor.colorConfig`

- 作用：注册编辑器颜色配置组
- 典型实现：`ColorConfigGroup`
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "platform.editor.colorConfig",
  "class": "demo.plugin.theme.DemoColorConfigGroup"
}
```

适合场景：

- 给编辑器主题补充颜色配置项
- 暴露自定义颜色分组

## `domain.menu.editor.text`

- 作用：注册文本编辑器菜单项
- 典型实现：文本编辑器菜单动作类
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "domain.menu.editor.text",
  "class": "demo.plugin.menu.DemoTextMenuAction"
}
```

适合场景：

- 针对纯文本编辑器增加动作
- 对通用文本内容增加处理能力

## `platform.theme.editor`

- 作用：注册编辑器主题
- 典型实现：`EditorTheme`
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "platform.theme.editor",
  "class": "demo.plugin.theme.DemoEditorTheme"
}
```

适合场景：

- 提供新的编辑器主题
- 调整编辑器语法配色和显示样式

## `domain.toolPageFactory`

- 作用：注册工具页工厂
- 典型实现：`ToolPageFactory`
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "domain.toolPageFactory",
  "class": "demo.plugin.page.DemoToolPageFactory"
}
```

适合场景：

- 侧边工具页
- 底部面板
- 与项目配套的浏览、控制、调试页面

## `domain.event.window`

- 作用：注册窗口事件
- 典型实现：`WindowEvent`
- 必填字段：`class`
- 可选字段：`scope`
- 支持 `scope`：是

```json
{
  "point": "domain.event.window",
  "class": "demo.plugin.event.DemoWindowEvent",
  "scope": {
    "unit": "project",
    "identifier": "demo.project"
  }
}
```

适合场景：

- 监听窗口打开、切换、关闭
- 针对特定工程类型做窗口联动

## `domain.windowFactory`

- 作用：注册窗口工厂
- 典型实现：`WindowFactory`
- 必填字段：`class`、`channel`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "domain.windowFactory",
  "class": "demo.plugin.window.DemoWindowFactory",
  "channel": "demo-preview"
}
```

适合场景：

- 为某类文件提供专用窗口
- 提供预览窗口、差异窗口、自定义编辑窗口

使用建议：

- `channel` 要稳定且可读
- `Window.getChannel()` 和 point 中的 `channel` 建议保持一致

## `domain.menu.windowTab`

- 作用：注册窗口标签页菜单项
- 典型实现：`TabMenuAction`
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "domain.menu.windowTab",
  "class": "demo.plugin.menu.DemoWindowTabMenuAction"
}
```

适合场景：

- 为窗口标签页增加右键菜单或附加操作
- 提供关闭、复制路径、特殊跳转等窗口级动作

## 常见错误

- `ToolPage` 使用了错误的公开包名
- `domain.windowFactory` 缺少 `channel`
- 将文件菜单动作误注册到 `domain.menu`
- 把明显只属于项目的窗口事件写成全局逻辑但不加 `scope`
