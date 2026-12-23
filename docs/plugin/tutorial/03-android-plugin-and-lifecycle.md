# 教程 03：`AndroidPlugin` 与插件生命周期

## 1. `AndroidPlugin` 是什么

`AndroidPlugin` 是 Android 平台插件最常用的入口基类。它继承自 `PluginApplication`，本身就是插件的运行时应用对象。

你可以把它理解成：

- 插件自己的入口
- 插件自己的初始化器
- 插件访问平台 `Framework / Service / Data` 的便捷入口

## 2. `AndroidPlugin` 提供了什么

`AndroidPlugin` 直接提供了这些便捷方法：

- `getFramework()`：拿到全局 `ContextFramework`
- `getService(key)`：按 `Key` 获取 Service
- `getData(key)`：按 `Key` 获取共享 Data

最小示例：

```java
package demo.plugin;

import com.rapid.api.framework.ServiceKeys;
import com.rapid.framework.program.android.DvmPluginDescriptor;
import com.rapid.framework.program.android.app.AndroidPlugin;

public class DemoPluginApp extends AndroidPlugin {
    @Override
    public void onInit(DvmPluginDescriptor descriptor) {
        var iconService = getService(ServiceKeys.ICON);
    }
}
```

## 3. 如何让入口类生效

必须在 `program.json` 中声明 `application` point：

```json
{
  "point": "application",
  "class": "demo.plugin.DemoPluginApp"
}
```

如果没有这项配置：

- `onInit()` 不会执行
- 插件生命周期方法不会执行
- 入口类里的动态初始化逻辑全部失效

## 4. 插件生命周期方法

`PluginApplication` 暴露了这些主要生命周期：

```java
package demo.plugin;

import android.net.Uri;

import com.rapid.framework.program.android.DvmPluginDescriptor;
import com.rapid.framework.program.android.app.AndroidPlugin;

public class DemoPluginApp extends AndroidPlugin {
    @Override
    public void onInit(DvmPluginDescriptor descriptor) {
        // 插件加载后初始化
    }

    @Override
    public void activate() {
        // 插件启用
    }

    @Override
    public boolean deactivate() {
        // 插件停用
        return false;
    }

    @Override
    public void onInstall() {
        // 插件安装
    }

    @Override
    public void onUninstall() {
        // 插件卸载
    }

    @Override
    public void onUiVisible() {
        // 插件界面可见时触发，按需使用
    }

    @Override
    public void openByUri(Uri uri) {
        // 插件通过外部 Uri 打开时触发，按需使用
    }
}
```

## 5. 每个生命周期适合做什么

### 5.1 `onInit(DvmPluginDescriptor descriptor)`

适合：

- 初始化插件资源
- 获取插件 `Resources` / `AssetManager`
- 注册 Service
- 准备缓存、词典、图标、命令

不适合：

- 长时间阻塞任务
- 假设某个项目已经打开
- 依赖尚未准备好的项目上下文

### 5.2 `activate()`

适合：

- 启用状态切换
- 恢复动态监听
- 打开需要启用后才运行的能力

### 5.3 `deactivate()`

适合：

- 释放监听器
- 关闭运行时资源
- 停止后台能力

### 5.4 `onInstall()` / `onUninstall()`

适合：

- 安装、卸载时的一次性处理
- 清理插件自己维护的缓存和状态

### 5.5 `onUiVisible()` / `openByUri(Uri uri)`

适合：

- 需要和可见界面联动的插件
- 需要处理外部启动、外部跳转的插件

## 6. `DvmPluginDescriptor` 有什么用

`DvmPluginDescriptor` 是插件运行时描述对象，常见用途包括：

- `getApplication()`：拿到插件自己的 `Application`
- `getAssetManager()`：访问插件 assets
- `getResources()`：访问插件 resources
- `getPackageInfo()`：读取插件包信息
- `findActivityByClassName(...)` / `findServiceByClassName(...)`：按需查询插件声明的组件

示例：

```java
@Override
public void onInit(DvmPluginDescriptor descriptor) {
    var resources = descriptor.getResources();
    var assets = descriptor.getAssetManager();
}
```

## 7. 入口类最常见的写法

### 7.1 获取平台 Service

```java
package demo.plugin;

import com.rapid.api.framework.ServiceKeys;
import com.rapid.framework.program.android.DvmPluginDescriptor;
import com.rapid.framework.program.android.app.AndroidPlugin;

public class DemoPluginApp extends AndroidPlugin {
    @Override
    public void onInit(DvmPluginDescriptor descriptor) {
        var menuService = getService(ServiceKeys.MENU);
        var languageService = getService(ServiceKeys.LANGUAGE);
    }
}
```

### 7.2 手动注册 Service

```java
package demo.plugin;

import com.rapid.framework.program.android.DvmPluginDescriptor;
import com.rapid.framework.program.android.app.AndroidPlugin;

public class DemoPluginApp extends AndroidPlugin {
    @Override
    public void onInit(DvmPluginDescriptor descriptor) {
        getFramework().registerService(DemoKeys.DEMO_SERVICE, new DemoServiceImpl());
    }
}
```

## 8. 推荐模式

推荐把入口类当作“插件装配层”，而不是“插件全部业务层”。

建议分工：

- `AndroidPlugin`：初始化、Service、资源、运行时装配
- point 对应类：真正承载具体能力

例如：

- `project.manager` 用扩展点类承载
- `project.language.engine` 用引擎类承载
- 图标或词典预热放在 `onInit()`

## 9. 常见错误

- 忘记声明 `application`
- 在 `onInit()` 中执行过重的阻塞任务
- 把 `AndroidPlugin` 当成所有功能的唯一入口
- 在入口类中直接依赖宿主内部实现
- 假设 `activate()` 一定先于所有项目能力执行
