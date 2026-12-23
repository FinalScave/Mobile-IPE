# 介绍
移动IPE是对新一代面向多领域、一体化的开放工程平台集合的总称，其包含多个子平台(如结绳、QiStudio等)，
移动IPE支持以插件的形式向移动IPE平台内集成多领域、多类型工程的管理和开发功能。详细介绍见[详细介绍](docs/project/介绍.md)，完整文档地图见[文档总览](docs/project/文档总览.md)。

# 初始化项目
## Windows执行shell配置
如果为Windows系统，请在PowerShell开启shell执行策略：
```shell
Set-ExecutionPolicy Unrestricted
```
## Windows环境下C++工具链安装
安装 [MinGW64](https://zenlayer.dl.sourceforge.net/project/mingw-w64/Toolchains%20targetting%20Win64/Personal%20Builds/mingw-builds/8.1.0/threads-posix/sjlj/x86_64-8.1.0-release-posix-sjlj-rt_v6-rev0.7z) 和 [CMake](https://cmake.org/files/v3.10/cmake-3.10.2-win64-x64.msi)；

# Rapid框架
参见[Rapid框架介绍](docs/project/Rapid架构.md)

# 插件开发
参见[插件开发文档](docs/plugin/README.md)

# 开发规范
本项目开发规范参见[开发规范](docs/project/开发规范.md)

# 维护状态与开源许可协议（严禁商用）
本项目现已进入**维护状态**（不再新增功能，仅修复严重 Bug），并以源码开放形式发布供学习与技术研究。

本仓库原创代码及修改部分采用 **[Mobile-IPE 非商业强传染源码许可协议 v1.0](LICENSE)**：
- **严禁一切商业用途**：未经版权方（`qiplat@foxmail.com` / `iscave@163.com`）事先书面商业授权，禁止任何个人、团队或企业将本项目及其衍生作品用于收费分发、广告/会员/内购变现、套壳上架、企业商业生产、外包交付、商业云服务等任何直接或间接商业用途。
- **强传染性开源（Strong Copyleft）**：允许个人学习、研究与非商业修改；任何基于本项目的修改、二次开发、集成打包或网络服务衍生作品，**必须以完全相同的本协议完整公开全部源代码**，禁止闭源或变更协议。
- **强制保留署名**：必须完整保留原始版权声明、作者署名、出处链接及 [LICENSE](LICENSE) 全文，严禁去版权套壳或冒充原创。
- **违规商用严格追责**：一旦违反禁止商用或开源义务，授权立即自动终止，版权方保留依法追究民事赔偿（含违法所得、法定赔偿及全部律师/公证/取证等维权开支）、平台下架、行政处罚乃至刑事责任的一切权利。项目进入维护状态绝不等于放弃版权。
- **第三方开源组件**：仓库中包含的第三方开源组件（如 `sora-editor`、`FluidMarkdown`、`BeanShell`、`Android Terminal Emulator`、`AOSP DX`、`OpenJDK` 组件等）仍遵循其各自原有开源协议，详见 [LICENSE](LICENSE)。