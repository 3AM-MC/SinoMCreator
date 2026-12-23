# 本土化模块说明

本目录维护 `3AM·SinoMCreator` 的宿主改动、内置插件源码和可复现的构建检查入口。产品定位与许可信息见根目录 [README](../README.md)。

## 目录

```text
sino/
├─ README.md                 本说明
├─ build-runtime.ps1         在仓库外重建五份插件并展开到运行目录
├─ audit-runtime.ps1         检查内置插件元数据、文件数量和模板一致性
├─ plugin-sources/           四款生成器与 Fluent 主题的 vendored 源码
└─ tools/add-jcef.init.gradle  宿主 JCEF 编译验证的初始化脚本
tools/localization/verify-localization.ps1   仓库静态配置检查
```

`plugin-sources/<id>` 保留各插件自身的构建文件、资源和 `docs/`；运行时只加载由构建归档展开的 `plugins/<id>`，不会读取这些源码目录中的文档或构建缓存。

## 宿主行为

- 默认语言由独立的 `L10N.DEFAULT_LANGUAGE = zh_CN` 提供，英文仍是翻译回退基底；`UISection.language` 引用它。
- `HiddenSection.uiTheme` 默认 `fluent_dark`；`ThemeManager` 仅在主题不可用时回退 `default_dark`。已保存的用户选择优先。
- 四份生成器内置为 `plugins/generator-forge-26.3`、`plugins/generator-fabric-26.3`、`plugins/generator-fabric-26.4.1`、`plugins/generator-fabric-1.21.1`；Fluent 主题为 `plugins/mcreator-fluent`，主题 ID 为 `fluent_dark` / `fluent_light`。
- 生成器运行目录的 `plugin.json` 不再声明版本白名单，Fabric 26.4.1 不再声明 `updateJSONURL`；版本兼容性交给宿主加载判断。Fluent 保留上游元数据并按兼容规则加载。
- 统计、Discord RPC、上游资讯/更新/MOTW 已改为无外联实现。内置插件工程构建使用国内镜像；宿主根工程与内置模板也使用国内镜像。生成工程时，模板对仓库的改写以各模板 `workspacebase` 为准。
- 品牌显示名集中在 `MCreatorApplication.BRAND_NAME`，图形资源位于 `src/main/resources/net/mcreator/ui/res/`；GPL、Pylo 事实署名和第三方许可不删除。

## 重建内置插件

要求：JDK 25，以及可用的 Gradle 9.9.3 启动器。路径只通过环境变量或参数传入；脚本拒绝把缓存、日志、中间构建或校验报告写进源码仓库。

```powershell
$env:SINO_JDK_HOME = '<JDK-25-HOME>'
$env:SINO_GRADLE_BAT = '<GRADLE-9.9.3-HOME>\bin\gradle.bat'
pwsh -NoProfile -File .\sino\build-runtime.ps1
```

可选参数：`-JdkHome`、`-GradleBat`、`-GradleUserHome`、`-LogsRoot`、`-BuildWorkRoot`、`-SkipBuild`。未指定目录时，缓存、日志、临时工程和报告默认位于仓库上级目录的 `.local/`（`gradle-user-home`、`build-logs`、`build-work`、`reports`）。重建先复制到仓库外的工作副本，依次执行 `clean build --offline --no-daemon --console=plain`，再将归档清空展开到 `plugins/<id>`。`-SkipBuild` 只复用已有构建归档，不执行新构建。

各插件的内层来源提交见下表；表内提交属于各自上游插件工程，不是本仓库的提交哈希。

| 运行目录 ID | 来源工程 | 来源提交 |
|---|---|---|
| `generator-forge-26.3` | Forge 26.3 生成器 | `116338c` |
| `generator-fabric-26.3` | Fabric 26.3 生成器 | `c807317` |
| `generator-fabric-26.4.1` | Fabric 26.4.1 生成器 | `cde6e26` |
| `generator-fabric-1.21.1` | Fabric 1.21.1 生成器 | `c67eb31` |
| `mcreator-fluent` | Fluent 主题插件 | `ff9ed00` |

同步干净源码后需要重新应用本分支对插件构建配置、元数据和模板的镜像化改动，不能直接用干净源码覆盖已修改的 vendored 目录。

## 验证与已知边界

```powershell
pwsh -NoProfile -File .\tools\localization\verify-localization.ps1
pwsh -NoProfile -File .\sino\audit-runtime.ps1
```

静态校验覆盖 Wrapper、Gradle 镜像配置、默认语言/主题、外联入口、品牌文本与打包脚本下载域名的关键条件；运行目录审计检查插件元数据、目录内 `workspacebase` 与对应源码是否一致，以及运行目录中的模板仓库配置。完整离线重建通过不代表图形界面已验收。

宿主使用普通 JDK 25 直接编译时会因缺少 JCEF 模块而在未改动的 Chromium 界面类报 `程序包 org.cef 不存在`。`sino/tools/add-jcef.init.gradle` 为验证环境指定带 JCEF 的 JBR 25 并启用模块，仅是编译验证辅助，不是发行运行依赖。

**网络边界**：镜像配置只覆盖 Gradle 可见的仓库、Wrapper 与 Loom 端点。ForgeGradle 的 mavenizer 内部以及 Loom 自身可能存在独立于仓库声明的直接 HTTP 请求；这些第三方实现未被内核级拦截，也未对生成后的工程进行全链路抓包或联网构建验收。原生 GUI 中打开外部帮助/社区链接仍会访问外部站点。

**发行边界**：已验证内置插件真实离线重建和宿主编译；尚未验证 GUI 端到端流程、四款生成器生成工程的完整依赖解析与构建、Windows 安装包的实际产出与安装，以及 macOS/Linux 打包脚本的显示名替换。相关验证清单与历史说明保存在仓库外的项目文档中，不随源码仓库提交。

## 许可与署名

本仓库的上游兼容代码遵循 MCreator 原有 GPL-3.0 及文件级例外；版权和第三方声明见根目录 `LICENSE.txt`、`license/` 与原文件头。不要删除上游版权、Pylo 事实署名或许可文本。新品牌名称、自主图形资源和新增脚本的归属以项目实际权利人与发布说明为准。
