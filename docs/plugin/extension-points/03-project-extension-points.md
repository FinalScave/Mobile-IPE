# 扩展点：project 类

这一组 point 面向工程、文件、语言和工具链，是插件开发里最常用的一组。

## 通用说明

- 大部分 `project.*` point 都和某种工程类型有关
- 其中不少 point 支持 `scope`
- 如果你的能力只属于某类工程，建议优先加 `scope`

推荐写法：

```json
"scope": {
  "unit": "project",
  "identifier": "demo.project"
}
```

## `project.component`

- 作用：注册项目组件工厂
- 典型实现：`ComponentFactory<?>`
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "project.component",
  "class": "demo.plugin.component.DemoComponentFactory"
}
```

适合场景：

- 给工程类型增加组件工厂
- 在工程体系中挂接扩展组件

## `project.creationOption`

- 作用：注册新建工程入口
- 典型实现：`ProjectCreationOption`
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "project.creationOption",
  "class": "demo.plugin.project.DemoProjectCreationOption"
}
```

适合场景：

- 在新建工程界面增加创建方式
- 为插件工程提供专门入口

## `project.menu.file`

- 作用：注册项目文件菜单项
- 典型实现：`FileMenuAction`
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "project.menu.file",
  "class": "demo.plugin.menu.DemoFileMenuAction"
}
```

适合场景：

- 文件树右键菜单
- 针对项目文件的打开、转换、生成、同步操作

## `project.language.engine`

- 作用：注册语言引擎
- 典型实现：`LanguageEngine`，常见做法是继承 `DefaultLanguageEngine`
- 必填字段：`class`、`language`
- 可选字段：`scope`
- 支持 `scope`：是

```json
{
  "point": "project.language.engine",
  "class": "demo.plugin.lang.DemoLanguageEngine",
  "language": "demo.lang",
  "scope": {
    "unit": "project",
    "identifier": "demo.project"
  }
}
```

适合场景：

- 补全、诊断、定义跳转、悬停、重命名等编辑能力

## `project.language`

- 作用：注册语言工厂
- 典型实现：`LanguageFactory`
- 必填字段：`class`
- 可选字段：`scope`
- 支持 `scope`：是

```json
{
  "point": "project.language",
  "class": "demo.plugin.lang.DemoLanguageFactory",
  "scope": {
    "unit": "project",
    "identifier": "demo.project"
  }
}
```

适合场景：

- 文件后缀到语言对象的映射
- 为特定工程增加语言支持

## `project.file.openWithEditor`

- 作用：声明哪些文件类型默认使用编辑器打开
- 典型实现：纯配置 point，无需实现接口
- 必填字段：`fileTypes`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "project.file.openWithEditor",
  "fileTypes": "demo,dml"
}
```

适合场景：

- 让某些后缀文件直接走编辑器打开通道

## `project.language.operatorProvider`

- 作用：注册语言快捷符号提供器
- 典型实现：`OperatorProvider`
- 必填字段：`class`、`id`
- 可选字段：`scope`
- 支持 `scope`：是

```json
{
  "point": "project.language.operatorProvider",
  "class": "demo.plugin.lang.DemoOperatorProvider",
  "id": "demo.lang",
  "scope": {
    "unit": "project",
    "identifier": "demo.project"
  }
}
```

适合场景：

- 为语言提供快捷符号、操作符辅助能力

## `project.event.file`

- 作用：注册项目文件事件
- 典型实现：`ProjectFileEvent`
- 必填字段：`class`
- 可选字段：`scope`
- 支持 `scope`：是

```json
{
  "point": "project.event.file",
  "class": "demo.plugin.event.DemoProjectFileEvent",
  "scope": {
    "unit": "project",
    "identifier": "demo.project"
  }
}
```

适合场景：

- 监听文件增删改、文件变化后的联动逻辑

## `project.event.fileUi`

- 作用：注册项目文件 UI 事件
- 典型实现：`ProjectFileUiEvent`
- 必填字段：`class`
- 可选字段：`scope`
- 支持 `scope`：是

```json
{
  "point": "project.event.fileUi",
  "class": "demo.plugin.event.DemoProjectFileUiEvent",
  "scope": {
    "unit": "project",
    "identifier": "demo.project"
  }
}
```

适合场景：

- 处理文件树、文件界面相关联动

## `project.event.lifecycle`

- 作用：注册项目生命周期事件
- 典型实现：`ProjectLifecycleEvent`
- 必填字段：`class`
- 可选字段：`scope`
- 支持 `scope`：是

```json
{
  "point": "project.event.lifecycle",
  "class": "demo.plugin.event.DemoProjectLifecycleEvent",
  "scope": {
    "unit": "project",
    "identifier": "demo.project"
  }
}
```

适合场景：

- 在项目打开、关闭、切换时触发插件逻辑

## `project.manager`

- 作用：注册项目管理器
- 典型实现：`ProjectManager`
- 必填字段：`class`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "project.manager",
  "class": "demo.plugin.project.DemoProjectManager"
}
```

适合场景：

- 定义一种完整工程类型

## `project.template`

- 作用：注册工程模板
- 典型实现：`Template`
- 必填字段：`class`
- 可选字段：`scope`
- 支持 `scope`：是

```json
{
  "point": "project.template",
  "class": "demo.plugin.project.DemoTemplate",
  "scope": {
    "unit": "project",
    "identifier": "demo.project"
  }
}
```

适合场景：

- 为某个工程类型增加模板
- 提供向导式初始化内容

## `project.file.creationOption`

- 作用：注册文件创建选项
- 典型实现：文件创建选项接口或实现类
- 必填字段：`class`
- 可选字段：`scope`
- 支持 `scope`：是

```json
{
  "point": "project.file.creationOption",
  "class": "demo.plugin.file.DemoFileCreateOption",
  "scope": {
    "unit": "project",
    "identifier": "demo.project"
  }
}
```

适合场景：

- 为工程增加新的文件创建入口

## `project.file.expansionCase`

- 作用：注册文件展开规则
- 典型实现：文件展开规则接口或实现类
- 必填字段：`class`、`fileTypes`
- 可选字段：`scope`
- 支持 `scope`：是

```json
{
  "point": "project.file.expansionCase",
  "class": "demo.plugin.file.DemoExpandCase",
  "fileTypes": "jar,zip",
  "scope": {
    "unit": "project",
    "identifier": "demo.project"
  }
}
```

适合场景：

- 为压缩包、容器文件、特殊结构文件提供展开能力

## `project.file.openingOption`

- 作用：注册文件打开方式
- 典型实现：文件打开选项接口或实现类
- 必填字段：`class`、`fileTypes`
- 可选字段：`override`、`scope`
- 支持 `scope`：是

```json
{
  "point": "project.file.openingOption",
  "class": "demo.plugin.file.DemoOpeningOption",
  "fileTypes": "md,demo",
  "override": true,
  "scope": {
    "unit": "project",
    "identifier": "demo.project"
  }
}
```

适合场景：

- 为某些文件后缀提供自定义打开逻辑
- 用新的打开方式覆盖默认行为

## `project.toolchain`

- 作用：注册工具链工具
- 典型实现：`Tool`
- 必填字段：`class`、`tool`
- 可选字段：无
- 支持 `scope`：否

```json
{
  "point": "project.toolchain",
  "tool": "demoCompiler",
  "class": "demo.plugin.toolchain.DemoCompilerTool"
}
```

适合场景：

- 接入编译器、构建器、打包器、脚本工具

## 常见错误

- `project.language.engine` 的 `language` 和 `LanguageFactory#getLanguageId()` 不一致
- 本该按工程隔离的能力没有写 `scope`
- `project.file.openingOption` 想覆盖默认行为却漏写 `override`
- `project.manager` 的 `getIdentifier()` 和 `scope.identifier` 不一致
- 把全局能力误写成 `project.*` point
