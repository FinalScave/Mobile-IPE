# AI基座插件

抽象AI相关的基本服务，为其他插件提供AI基座能力。

**Tips：暂时不继续完善，先在安卓AI插件内试试水。**

## 目录
- api: 定义AI基础接口和关键常量
  - AIBaseKeys.java: AI基础键值定义
  - LLMService.java: 大语言模型服务接口
  - LLMTaskType.java: LLM任务类型枚举
  - LLMTaskTypeDesc.java: LLM任务类型描述

- service: 核心服务实现
  - LLMServiceImpl.kt: LLM服务实现类

- setting: 配置相关模块
  - model/LLMConfig.kt: LLM配置数据模型
  - AIBaseSettingsBuilder.kt: AI基础设置构建器
  - AISettingsSPKeys.kt: SharedPreferences键值定义
  - LLMConfigPage.kt: LLM配置页面
  - LLMTaskConfigPage.kt: LLM任务配置页面

- utils: 工具类
  - CustomOkHttpClientBuilder.java: 自定义OkHttp客户端构建器
  - OkHttpClientAdapter.java: OkHttp客户端适配器

- AIPluginApplication.java: 插件应用主类

## 能力清单
- [x] LLM Service
- [ ] Agent Service
- [ ] IDE AI Engine
