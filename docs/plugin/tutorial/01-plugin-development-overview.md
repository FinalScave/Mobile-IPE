# 教程 01：插件开发总览

## 1. 插件开发的基本模型

一个插件通常由三部分组成：

1. API 依赖
2. 插件清单 `program.json`
3. Java / Kotlin 实现类

其中：

- API 依赖决定你能调用哪些公开接口
- `program.json` 决定插件如何被宿主识别
- 实现类负责真正提供能力

## 2. 插件能力通常分成哪几类

### 2.1 Project 插件

适合：

- 新工程类型
- 工程模板
- 工程识别
- 文件树规则
- 文件创建、打开、展开规则
- 工具链接入

### 2.2 Language 插件

适合：

- 文件后缀与语言关联
- 代码补全
- 诊断
- 悬停提示
- 定义跳转
- 重命名
- 签名帮助

### 2.3 UI 插件

适合：

- ToolPage
- Window
- 工作台菜单
- 编辑器菜单
- 标签页菜单
- 设置页
- 主题与图标

### 2.4 平台能力插件

适合：

- 全局 Service
- 搜索引擎
- 命令
- 超链接处理
- 系统事件
- 日志事件

## 3. 声明式扩展和入口式扩展

### 3.1 声明式扩展

通过 `program.json` 的 `extension` 数组声明 point。

示例：

```json
{
  "point": "project.manager",
  "class": "demo.plugin.DemoProjectManager"
}
```

适合：

- `ProjectManager`
- `LanguageFactory`
- `LanguageEngine`
- ToolPageFactory
- WindowFactory
- 菜单动作
- 文件规则类扩展

### 3.2 入口式扩展

通过 `AndroidPlugin` 在运行时执行初始化逻辑。

适合：

- 初始化缓存、词典、资源
- 动态注册 Service
- 根据环境决定是否启用某项功能
- 做插件级生命周期处理

## 4. 推荐的组合方式

推荐把插件分成两层：

- `program.json` 负责声明静态能力
- `AndroidPlugin` 负责动态初始化

这能避免两个极端：

- 所有逻辑都塞进入口类
- 所有逻辑都试图靠 point 硬配出来

## 5. 典型开发流程

1. 明确插件目标属于哪一类
2. 找到对应 point 和公开 API
3. 先写最小类和最小 `program.json`
4. 先让插件被宿主识别
5. 再逐步补细节
6. 最后整理版本和依赖

## 6. 一个完整但最小的插件骨架

### 6.1 入口类

```java
package demo.plugin;

import com.rapid.framework.program.android.DvmPluginDescriptor;
import com.rapid.framework.program.android.app.AndroidPlugin;

public class DemoPluginApp extends AndroidPlugin {
    @Override
    public void onInit(DvmPluginDescriptor descriptor) {
        // 初始化逻辑
    }
}
```

### 6.2 清单

```json
{
  "id": "demo.plugin.hello",
  "name": "Hello Plugin",
  "engine": "plugin",
  "description": "最小插件示例",
  "versionCode": 1,
  "versionName": "1.0.0",
  "minSupport": 1,
  "vendor": {
    "name": "Demo"
  },
  "extension": [
    {
      "point": "application",
      "class": "demo.plugin.DemoPluginApp"
    }
  ]
}
```

## 7. 如何选择开发入口

### 目标是工程类型

优先看：

- `project.manager`
- `project.template`
- `project.creationOption`
- `project.file.*`

### 目标是语言能力

优先看：

- `project.language`
- `project.language.engine`
- `project.language.operatorProvider`

### 目标是界面能力

优先看：

- `domain.toolPageFactory`
- `domain.windowFactory`
- `domain.menu*`
- `platform.theme.*`
- `platform.settingsBuilder`

### 目标是全局能力

优先看：

- `platform.service`
- `platform.command`
- `platform.icon`
- `platform.searchEngine`

## 8. 开发建议

- point 能解决的问题优先用 point
- 运行时初始化放到 `AndroidPlugin`
- 只依赖 API jar，不依赖宿主内部实现
- 对项目相关能力优先使用 `scope`
- 让代码结构和 point 结构保持一致，便于维护

## 9. 常见误区

### 9.1 所有逻辑都写在 `AndroidPlugin`

会导致入口类越来越大，也不便于按能力拆分。

### 9.2 不区分全局能力和项目能力

例如语言能力、ToolPage、文件规则通常应该跟项目类型绑定，而不是全局生效。

### 9.3 先写大而全的插件，再验证清单

正确顺序是先保证最小插件能被识别，再逐步加能力。

## 10. 下一步建议

- 需要写清单：看 [工程结构与 `program.json`](./02-project-structure-and-program-json.md)
- 需要写入口类：看 [`AndroidPlugin` 与插件生命周期](./03-android-plugin-and-lifecycle.md)
- 需要写工程、语言、界面类：看 [开发 Project / Language / UI 插件](./04-develop-project-language-and-ui-plugins.md)
