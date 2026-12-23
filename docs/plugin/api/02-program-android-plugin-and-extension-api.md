# API 02：`Program` / `AndroidPlugin` / `Extension`

## 1. 什么是 Program

宿主识别插件时，首先识别的是一个 Program。对插件开发者来说，最直观的载体就是 `program.json`。

你可以把它理解成：

- 一个插件运行单元
- 一个带有元信息和扩展点声明的包
- 宿主扫描、安装、激活的基本对象

## 2. `program.json` 和 Program 的关系

`program.json` 决定了 Program 的核心信息：

- `id`
- `name`
- `engine`
- `versionCode`
- `versionName`
- `minSupport`
- `vendor`
- `require`
- `extension`

也就是说，宿主并不是先“看到一个 Java 类”，而是先“看到一个 Program 清单”。

## 3. `ProgramDescriptor`

`ProgramDescriptor` 表示插件描述信息。

典型用途：

- 判断当前插件是谁
- 读取插件版本信息
- 读取安装后的元数据

外部插件开发时，通常不会直接大量操作它，但理解它有助于理解插件是如何被宿主管理的。

## 4. `DvmPlugin`、`PluginApplication`、`AndroidPlugin`

### 4.1 `DvmPlugin`

Android 平台插件的基础接口，本身就带有插件生命周期能力。

### 4.2 `PluginApplication`

`PluginApplication` 是 Android 插件运行时应用对象基类，定义了完整生命周期方法：

- `onInit(DvmPluginDescriptor descriptor)`
- `activate()`
- `deactivate()`
- `onInstall()`
- `onUninstall()`
- `onUiVisible()`
- `openByUri(Uri uri)`

### 4.3 `AndroidPlugin`

`AndroidPlugin` 是最常用的入口基类，在 `PluginApplication` 基础上增加了：

- `getFramework()`
- `getService(key)`
- `getData(key)`

所以外部插件开发通常直接继承 `AndroidPlugin`。

## 5. `DvmPluginDescriptor`

`DvmPluginDescriptor` 是 Android 插件运行时最重要的描述对象之一。

常见能力包括：

- `getApplication()`
- `getAssetManager()`
- `getResources()`
- `getPackageInfo()`
- `findActivityByClassName(...)`
- `findServiceByClassName(...)`
- `getActivities()` / `getServices()` / `getReceivers()` / `getProviders()`

适合场景：

- 插件初始化时获取资源
- 处理插件自己声明的 Android 组件
- 查询插件包信息

## 6. 最小入口类

```java
package demo.plugin;

import com.rapid.framework.program.android.DvmPluginDescriptor;
import com.rapid.framework.program.android.app.AndroidPlugin;

public class DemoPluginApp extends AndroidPlugin {
    @Override
    public void onInit(DvmPluginDescriptor descriptor) {
    }
}
```

对应清单：

```json
{
  "point": "application",
  "class": "demo.plugin.DemoPluginApp"
}
```

## 7. `ExtensionPoint` 和 `extension`

point 是插件能力接入宿主的声明式入口。

最直接的写法就是 `program.json` 里的 `extension`：

```json
{
  "point": "project.manager",
  "class": "demo.plugin.DemoProjectManager"
}
```

point 决定：

- 你的类会被注册到哪里
- 需要填写哪些字段
- 是否支持 `scope`

## 8. `ExtensionManager` 和激活器

外部开发者通常不需要直接调用 `ExtensionManager`，但要理解它背后的机制：

- 宿主扫描 `program.json`
- 找到每一项 `extension`
- 根据 `point` 找到对应的扩展点定义
- 由激活器把你的类注册到相应系统中

这意味着：

- point 名称必须准确
- 字段必须完整
- 类必须实现 point 预期的公开接口或基类

## 9. `application` point 的特殊性

`application` 和普通 point 的最大区别是：

- `application` 决定插件入口
- 其它 point 决定插件功能扩展

一个插件可以只有 `application`，此时它只是一个最小入口插件。

也可以同时拥有 `application + 多个功能 point`，这才是更常见的形态。

## 10. 插件入口和扩展点如何配合

推荐模式：

- 入口类负责初始化和动态装配
- point 负责静态声明功能

示例：

```json
{
  "extension": [
    {
      "point": "application",
      "class": "demo.plugin.DemoPluginApp"
    },
    {
      "point": "platform.service",
      "class": "demo.plugin.api.DemoService",
      "implClass": "demo.plugin.service.DemoServiceImpl"
    },
    {
      "point": "project.manager",
      "class": "demo.plugin.project.DemoProjectManager"
    }
  ]
}
```

这种写法里：

- `application` 负责插件入口
- `platform.service` 负责全局服务
- `project.manager` 负责工程类型扩展

## 11. `require` 和 `open`

### 11.1 `require`

用于声明插件依赖。

适合：

- 依赖其它插件先加载
- 依赖其它插件提供 Service 或能力

### 11.2 `open`

用于向其它插件开放扩展点或能力，是更高级的插件协作方式。普通单体插件开发通常不需要先使用它。

## 12. 开发建议

- 插件一开始先做最小 `application`
- 功能扩展再逐步加到 `extension`
- 保持入口类和 point 类职责清晰
- `program.json` 的 `id`、point、类名要长期稳定
