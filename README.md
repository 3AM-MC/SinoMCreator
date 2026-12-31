<img width="1312" alt="banner" src="https://github.com/user-attachments/assets/7c8d0e92-47d9-4945-8be7-f3ecf0ff4484" />


# SinoMCreator

面向中文开发者的 MCreator 本土化分支。保留 MCreator 的模组、数据包、资源包与附加包制作能力，重点调整构建来源、默认界面、内置生成器和分发依赖。

> 本项目是基于上游 MCreator 的独立分支，不是 Pylo 官方发行版，也不代表上游认可或支持。

## 主要改动

- **Gradle 与依赖仓库**：Gradle Wrapper 分发地址指向华为云，不写入 `distributionSha256Sum`。生成的模组工程优先使用阿里云、腾讯云、华为云与 BMCLAPI；镜像未收录的构件（如 ForgeGradle 插件、Fabric Loom 快照、Fabric API、NeoForge 运行时）再回退到对应的官方仓库。这是仓库配置层面的顺序约束，第三方构建工具内部的直接请求不受其约束。
- **默认简体中文**：新用户的默认界面语言为简体中文，已有的语言偏好不会被覆盖。
- **默认主题**：新用户默认使用 Fluent Dark 主题，主题缺失时退回深色默认主题。
- **启动与隐私**：禁用 Google Analytics、Discord Rich Presence 和上游更新/资讯/每周推荐请求；移除开始页的资讯区块、官网点击跳转和检查更新菜单。用户主动打开的帮助与社区链接保留。
- **品牌**：窗口、开始页、启动画面、关于页、应用图标和 Windows 发行元数据使用 `SinoMCreator`；保留上游 GPL 许可、事实署名和第三方许可。
- **发行输入**：平台准备脚本只使用本地预置的构建工具归档，缺少归档时明确失败；Windows 签名时间戳仅在显式配置时启用。

## 构建源码

准备 JDK 。宿主含 Chromium 界面组件，编译需使用带 `jcef` 模块的 JBR 或将 JCEF 加入模块路径。Gradle Wrapper 会按项目配置获取 Gradle。

```powershell
.\gradlew.bat --no-daemon compileJava
```

Linux / macOS 使用 `./gradlew --no-daemon compileJava`。不同开发机的 JDK/JBR 路径通过环境变量或 Gradle 工具链参数提供，不要把本机路径提交到仓库。


## 许可证与上游署名

MCreator 及其兼容代码按 GPL-3.0（及其文件声明的例外）发布，版权归 Pylo 与上游贡献者所有；原许可证与第三方声明保留在 `LICENSE.txt` 和 `license/`。新增的本土化配置与独立品牌资源不属于上游官方发行物。MCreator、Pylo 名称及原标识仅用于说明来源与事实署名；新发行物使用 `SinoMCreator` 名称和独立图形标识，避免与官方发行版混淆。

MCreator 上游项目与文档：<https://mcreator.net/>。本项目的问题与修改请提交到本分支仓库，不要以上游官方名义发布。
