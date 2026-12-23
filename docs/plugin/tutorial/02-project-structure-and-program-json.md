# 教程 02：工程结构与 `program.json`

## 1. 推荐的最小工程结构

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

说明：

- `resources/META-INF/program.json` 是宿主识别插件的关键
- `res/` 和 `assets/` 只有在插件需要 Android 资源时才需要
- `libs/` 只放编译期需要的公开 API jar

## 2. Gradle 依赖写法

### 2.1 本地 jar

```groovy
dependencies {
    compileOnly files("libs/studio-api-<version>.jar")
}
```

### 2.2 Maven

```groovy
repositories {
    mavenCentral()
}

dependencies {
    compileOnly("com.qiplat:studio-api:<version>")
}
```

### 2.3 为什么用 `compileOnly`

因为：

- 编译时需要 API
- 运行时由宿主提供实现
- 如果使用 `implementation`，容易把宿主 API 一起打进插件包

## 3. `program.json` 的位置

必须放在：

```text
src/main/resources/META-INF/program.json
```

放错位置时，常见现象是：

- 宿主扫描不到插件
- 插件 id、名称完全不显示
- point 没有被激活

## 4. `program.json` 常用字段说明

| 字段 | 说明 | 是否常用 |
| --- | --- | --- |
| `id` | 插件唯一标识，建议稳定不变 | 必填 |
| `name` | 插件显示名称 | 必填 |
| `engine` | 插件引擎，Android 插件通常为 `plugin` | 必填 |
| `description` | 插件描述 | 建议填写 |
| `versionCode` | 数值版本号 | 必填 |
| `versionName` | 展示版本号 | 必填 |
| `minSupport` | 最低支持宿主版本 | 建议准确填写 |
| `vendor` | 作者信息 | 建议填写 |
| `require` | 依赖的插件 id 列表 | 按需 |
| `extension` | 扩展点声明数组 | 几乎总会用到 |
| `open` | 向其他插件开放的扩展点 | 高级用法 |

### 4.1 `vendor` 示例

```json
"vendor": {
  "name": "Demo",
  "email": "demo@example.com",
  "url": "https://example.com"
}
```

### 4.2 `require` 示例

```json
"require": [
  "demo.base.plugin",
  "demo.language.core"
]
```

适用场景：

- 你的插件依赖另一个插件提供的 Service
- 你的插件需要另一个插件先被加载

## 5. 最小可运行清单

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

## 6. `extension` 如何写

`extension` 是一个数组，每一项都是一个 point 配置对象。每个 point 至少有：

- `point`
- point 要求的字段

### 6.1 注册入口类

```json
{
  "point": "application",
  "class": "demo.plugin.DemoPluginApp"
}
```

### 6.2 注册项目管理器

```json
{
  "point": "project.manager",
  "class": "demo.plugin.DemoProjectManager"
}
```

### 6.3 注册语言工厂

```json
{
  "point": "project.language",
  "class": "demo.plugin.DemoLanguageFactory",
  "scope": {
    "unit": "project",
    "identifier": "demo.project"
  }
}
```

### 6.4 注册语言引擎

```json
{
  "point": "project.language.engine",
  "class": "demo.plugin.DemoLanguageEngine",
  "language": "demo.lang",
  "scope": {
    "unit": "project",
    "identifier": "demo.project"
  }
}
```

### 6.5 注册 ToolPage

```json
{
  "point": "domain.toolPageFactory",
  "class": "demo.plugin.DemoToolPageFactory"
}
```

## 7. `scope` 如何使用

并不是所有 point 都支持 `scope`。支持 `scope` 的 point 通常是“项目相关”或“事件相关”能力。

### 7.1 项目作用域

```json
"scope": {
  "unit": "project",
  "identifier": "demo.project"
}
```

含义：只在 `demo.project` 工程类型下生效。

### 7.2 全局作用域

```json
"scope": {
  "unit": "global"
}
```

含义：在全局范围生效，通常用于日志事件、系统事件等。

## 8. 一个完整的项目 + 语言插件清单示例

```json
{
  "id": "demo.plugin.language",
  "name": "Demo Language Support",
  "engine": "plugin",
  "description": "为 Demo 工程提供语言能力",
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
    },
    {
      "point": "project.manager",
      "class": "demo.plugin.DemoProjectManager"
    },
    {
      "point": "project.language",
      "class": "demo.plugin.DemoLanguageFactory",
      "scope": {
        "unit": "project",
        "identifier": "demo.project"
      }
    },
    {
      "point": "project.language.engine",
      "class": "demo.plugin.DemoLanguageEngine",
      "language": "demo.lang",
      "scope": {
        "unit": "project",
        "identifier": "demo.project"
      }
    }
  ]
}
```

## 9. `program.json` 编写建议

- `id` 一旦发布，尽量不要再改
- `name` 可以面向用户表达功能，但 `id` 应稳定、可机器识别
- point 拆分要清晰，一个类尽量只服务一个 point
- 项目相关能力优先写 `scope`
- `require` 只写真实依赖，不要滥加

## 10. 常见错误

- `program.json` 不在 `META-INF` 下
- `engine` 写错
- `application` point 缺失，导致入口类不生效
- `project.language.engine` 缺少 `language`
- 在不支持 `scope` 的 point 上随意加 `scope`
- `class` 字段的类名和实际包名不一致
