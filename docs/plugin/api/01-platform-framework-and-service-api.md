# API 01：`Platform` / `Framework` / `Service`

## 1. `Platform` 是最常用的入口

`Platform` 是插件开发最常用的静态入口类。它把一些高频平台能力包装成了简单方法。

你通常会在这些场景使用它：

- 入口类中获取 framework 或 service
- 获取当前项目、当前 Activity、应用 Context
- 执行命令
- 打开文件选择器、控制台、浏览器

## 2. `Platform` 常用方法

### 2.1 获取框架与服务

```java
import com.rapid.api.Platform;
import com.rapid.api.framework.ServiceKeys;

var framework = Platform.getFramework();
var menuService = Platform.getService(ServiceKeys.MENU);
var languageService = Platform.getService(ServiceKeys.LANGUAGE);
```

### 2.2 获取上下文数据

```java
var activity = Platform.getActivity();
var applicationContext = Platform.getApplicationContext();
var currentProject = Platform.getProject();
```

### 2.3 打开常见页面或能力

```java
Platform.openBrowser("https://example.com");
Platform.openConsole("gradle tasks");
Platform.openFileSelector(new String[]{"java", "kt"}, file -> {
});
```

### 2.4 执行命令

```java
Platform.executeCommand("demo.command", null);
```

## 3. `ContextFramework` 是底层能力中心

`ContextFramework` 同时承担这些职责：

- Data 管理
- Service 管理
- Action 管理
- Event 框架能力
- Framework 管理

### 3.1 Data 能力

核心能力：

- `putData(key, value)`
- `getData(key)`
- `removeData(key)`
- `putLazyData(...)`
- `putWeakData(...)`

适合场景：

- 在框架、页面、动作之间共享上下文
- 传递当前对象或全局对象

### 3.2 Service 能力

最常见的用法是：

```java
var framework = Platform.getFramework();
var service = framework.getService(ServiceKeys.ICON);
```

如果你只做使用方，优先使用 `Platform.getService(...)`。

如果你是提供方，可以在运行时注册：

```java
getFramework().registerService(DemoKeys.DEMO_SERVICE, new DemoServiceImpl());
```

### 3.3 Action 能力

`ContextFramework` 还支持注册和执行 `Action` / `UndoableAction`。这更适合平台级行为，不是插件开发的第一入口，但在需要接入命令、撤销重做体系时会用到。

### 3.4 SharedPreferences / SystemPath / Notification

框架还直接提供：

- `getSharedPreferences()`
- `getSystemPath()`
- `getNotificationManager()`

适合：

- 保存插件设置
- 获取平台目录
- 发送通知或提示

## 4. `ServiceKeys` 怎么看

`ServiceKeys` 是公开的常用 service key 汇总。它把多组 service key 集中到一个接口里。

常用项包括：

- `ICON`
- `APP_THEME`
- `QUICK_PAGE`
- `COMMAND`
- `SETTINGS`
- `LANGUAGE`
- `STRUCTURE`
- `FILE_TYPE`
- `FILE_MENU`
- `TOOLCHAIN`
- `MENU`
- `PAGE`
- `WINDOW`
- `EDITOR_THEME`

示例：

```java
import com.rapid.api.Platform;
import com.rapid.api.framework.ServiceKeys;

var iconService = Platform.getService(ServiceKeys.ICON);
var settingsService = Platform.getService(ServiceKeys.SETTINGS);
var windowService = Platform.getService(ServiceKeys.WINDOW);
```

## 5. `ProjectServiceKeys` 和 `DomainServiceKeys`

如果你希望更明确地按模块取 service，也可以直接用分组 key。

```java
import com.rapid.api.Platform;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.project.ProjectServiceKeys;

var languageManager = Platform.getService(ProjectServiceKeys.LANGUAGE);
var projectStructure = Platform.getService(ProjectServiceKeys.STRUCTURE);
var pageService = Platform.getService(DomainServiceKeys.PAGE);
var editorTheme = Platform.getService(DomainServiceKeys.EDITOR_THEME);
```

适合场景：

- 你明确知道自己只在操作项目能力
- 你想减少 `ServiceKeys` 这种总入口的混用

## 6. `ProjectFramework`

`ProjectFramework` 是工程体系的管理入口。

它负责：

- 注册工程管理器
- 获取当前工程和当前工程管理器
- 识别某个目录属于哪种工程
- 导入工程、扫描工程预览
- 管理工程创建入口

### 6.1 常见用法

```java
import com.rapid.api.Platform;

var projectFramework = Platform.getProjectFramework();
var activeProject = projectFramework.getActiveProject();
var activeManager = projectFramework.getActiveManager();
```

### 6.2 运行时注册 `ProjectManager`

```java
Platform.getProjectFramework().registerManager(new DemoProjectManager());
```

虽然大多数情况下更推荐通过 point 注册，但运行时注册对动态能力仍然有用。

## 7. `Platform.withService(...)`

如果你希望用回调形式拿服务，可以用：

```java
import com.rapid.api.Platform;
import com.rapid.api.framework.ServiceKeys;

Platform.withService(ServiceKeys.ICON, iconService -> {
    // 使用 iconService
});
```

这种方式适合把使用逻辑收敛在一小段代码里。

## 8. 推荐实践

- 在插件代码里优先使用 `Platform`，而不是手动持有全局单例
- 使用 `ServiceKeys` / `ProjectServiceKeys` / `DomainServiceKeys` 明确服务边界
- 静态能力优先 point 注册，动态能力再运行时注册
- Data 只放真正共享的上下文，不要把所有对象都塞进去

## 9. 常见错误

- 在普通业务类里滥用全局 Data 代替明确参数
- 把所有注册逻辑都放到运行时，不使用 point
- 直接假设当前一定有活动工程或活动 Activity
- 用 `implementation` 引入 API 后再调用 `Platform`，导致打包边界出错
