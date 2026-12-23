# 插件开发文档

## 概览

这套文档用于说明如何基于插件 API 开发插件、声明扩展点、接入宿主能力，以及完成插件打包与集成。

插件可以扩展的能力包括但不限于：

- 新工程类型与工程模板
- 语言关联、补全、诊断、定义跳转、重命名、签名帮助
- ToolPage、Window、菜单、设置页、主题
- 文件创建、文件打开、文件展开规则
- 图标、搜索、命令、全局 Service、系统事件
- 工具链与项目级能力

## 先理解 5 个核心概念

### 1. API jar

插件开发只依赖公开 API。编译期引入 API jar，运行时由宿主提供真实实现。

### 2. `program.json`

插件清单。决定：

- 插件 id、名称、版本
- 插件入口类
- 扩展点声明
- 插件依赖关系

### 3. `AndroidPlugin`

Android 平台插件入口类。适合做初始化、Service 注册、资源准备、运行时条件判断。

### 4. point

point 是扩展点名称，例如：

- `application`
- `project.manager`
- `project.language`
- `project.language.engine`
- `domain.toolPageFactory`
- `platform.service`

### 5. `scope`

部分扩展点支持 `scope`，用于限制能力生效范围。最常见的是按工程类型限制：

```json
"scope": {
  "unit": "project",
  "identifier": "demo.project"
}
```

## 推荐开发路线

### 路线一：先做一个最小插件

1. 创建 Android 工程
2. 引入插件 API
3. 编写 `AndroidPlugin` 子类
4. 创建 `src/main/resources/META-INF/program.json`
5. 使用 `application` point 声明入口类

### 路线二：继续做能力扩展

- 做工程支持：看 `Project API` 和 `project.*` 扩展点
- 做语言支持：看 `Language API` 和 `project.language*` 扩展点
- 做界面能力：看 `Domain API` 和 `domain.*` 扩展点
- 做全局能力：看 `Platform / Framework / Service API` 和 `platform.*` 扩展点

## 插件 API 集成

插件开发通常有两种集成方式：本地 jar 和 Maven。

### 方式一：本地 jar

```groovy
dependencies {
    compileOnly files("libs/studio-api-<version>.jar")
}
```

说明：

- 推荐使用 `compileOnly`
- API 只用于编译期
- 不要把宿主 API 重复打进插件包

### 方式二：Maven

```groovy
repositories {
    mavenCentral()
}

dependencies {
    compileOnly("com.qiplat:studio-api:<version>")
}
```

说明：

- `groupId` 为 `com.qiplat`
- `artifactId` 为 `studio-api`
- 版本号按实际发布版本替换 `<version>`
- 仍然建议使用 `compileOnly`

## 推荐的最小工程结构

```text
my-plugin/
  libs/
    studio-api-<version>.jar
  src/
    main/
      java/
        demo/plugin/
          DemoPluginApp.java
      resources/
        META-INF/
          program.json
      res/
      assets/
  build.gradle
```

## Android 插件最小样例

### `build.gradle`

```groovy
plugins {
    id 'com.android.application'
}

android {
    namespace 'demo.plugin'
    compileSdk 33

    defaultConfig {
        applicationId "demo.plugin"
        minSdk 21
        targetSdk 33
        versionCode 1
        versionName "1.0.0"
    }
}

dependencies {
    compileOnly files("libs/studio-api-<version>.jar")
}
```

### `program.json`

文件位置：

```text
src/main/resources/META-INF/program.json
```

最小示例：

```json
{
  "id": "demo.plugin.hello",
  "name": "Hello Plugin",
  "engine": "plugin",
  "description": "最小 Android 插件示例",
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

### 入口类

```java
package demo.plugin;

import com.rapid.framework.program.android.DvmPluginDescriptor;
import com.rapid.framework.program.android.app.AndroidPlugin;

public class DemoPluginApp extends AndroidPlugin {
    @Override
    public void onInit(DvmPluginDescriptor descriptor) {
        // 插件初始化
    }
}
```

## 文档目录

### 教程

1. [插件开发总览](./tutorial/01-plugin-development-overview.md)
2. [工程结构与 `program.json`](./tutorial/02-project-structure-and-program-json.md)
3. [`AndroidPlugin` 与插件生命周期](./tutorial/03-android-plugin-and-lifecycle.md)
4. [开发 Project / Language / UI 插件](./tutorial/04-develop-project-language-and-ui-plugins.md)
5. [发布、版本与兼容策略](./tutorial/05-publishing-versioning-and-compatibility.md)

### API

1. [公开 API 总览](./api/00-api-overview.md)
2. [`Platform` / `Framework` / `Service` API](./api/01-platform-framework-and-service-api.md)
3. [`Program` / `AndroidPlugin` / `Extension` API](./api/02-program-android-plugin-and-extension-api.md)
4. [`Project` / `Language` / `Domain` / `VFS` API](./api/03-project-language-domain-and-vfs-api.md)

### 扩展点

1. [common 类扩展点](./extension-points/01-common-extension-points.md)
2. [domain 类扩展点](./extension-points/02-domain-extension-points.md)
3. [project 类扩展点](./extension-points/03-project-extension-points.md)

## 按目标查文档

- 只想先把插件跑起来：本页 + 教程 02 + 教程 03
- 想做工程类型：教程 04 + API 03 + `project.manager`
- 想做语言能力：教程 04 + API 03 + `project.language` / `project.language.engine`
- 想做菜单、ToolPage、Window：教程 04 + API 03 + `domain.*`
- 想查 point 字段：直接看 `extension-points/`

## 常见错误

- 用 `implementation` 引入 API，导致把宿主 API 打进插件包
- `program.json` 放错目录
- point 名称写错或字段缺失
- 所有逻辑都堆到 `AndroidPlugin` 中
- 语言能力没有使用 `scope`，导致在不相关工程中也生效
- 示例能编译，但 `program.json` 和类名对不上
