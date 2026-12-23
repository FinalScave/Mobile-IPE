# 教程 05：发布、版本与兼容策略

## 1. 发布前要确认什么

至少确认这些内容：

- `id` 已稳定
- `versionCode` 和 `versionName` 已更新
- `minSupport` 符合目标宿主版本
- `program.json` 中所有 `class` 都真实存在
- 只使用了公开 API
- API 依赖使用 `compileOnly`

## 2. 关于版本号

### 2.1 `versionCode`

适合机器判断升级顺序，建议单调递增。

### 2.2 `versionName`

面向用户显示，可读性更重要。

## 3. 关于 `id`

`id` 是插件的长期标识。

建议：

- 一旦发布，不轻易更改
- 使用稳定的命名空间风格，例如 `demo.plugin.language`
- 不要把临时试验性质的信息写进 `id`

## 4. 关于 `minSupport`

`minSupport` 反映插件最低支持的宿主版本。

建议：

- 你使用了较新的 point 或 API 时，要同步提高 `minSupport`
- 不要为了“看起来兼容更多版本”随意写低

## 5. 关于依赖插件

如果插件依赖另一个插件提供能力，使用 `require`：

```json
"require": [
  "demo.base.plugin"
]
```

适合场景：

- 依赖其它插件提供的 Service
- 依赖其它插件提供的点位或基础能力

## 6. 兼容策略建议

### 6.1 保持 `id` 稳定

升级版本时优先升级内容，不要频繁改变插件身份。

### 6.2 point 与类职责保持稳定

例如：

- `project.manager` 继续负责工程类型
- `project.language.engine` 继续负责语言编辑能力
- `domain.toolPageFactory` 继续负责工具页入口

### 6.3 尽量减少跨插件隐式耦合

如果一个插件依赖另一个插件，最好在 `require` 中显式写出。

## 7. 发布检查清单

- `build.gradle` 使用 `compileOnly`
- `program.json` 已更新版本号
- `application` point 正确
- 扩展点字段完整
- 需要 `scope` 的地方已声明
- 插件资源路径已检查
- 示例代码和清单中的包名一致

## 8. 建议的发布方式

推荐顺序：

1. 先做最小插件验证宿主可识别
2. 再逐步增加 point
3. 每次增加一类能力后再发版
4. 把 `program.json` 和代码结构长期保持一致
