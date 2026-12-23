param(
    [string]$RepoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path,
    [string]$ReportPath = ''
)

$ErrorActionPreference = 'Stop'
$RepoRoot = (Resolve-Path -LiteralPath $RepoRoot).Path.TrimEnd('\')
$issues = [System.Collections.Generic.List[string]]::new()
$checks = [System.Collections.Generic.List[string]]::new()

function Add-Issue([string]$Message) { $script:issues.Add($Message) }
function Add-Pass([string]$Message) { $script:checks.Add($Message) }
function Relative([string]$Path) { $Path.Substring($RepoRoot.Length + 1).Replace('\', '/') }

# Verification reports are local machine state, not part of the source tree.
if ([string]::IsNullOrWhiteSpace($ReportPath)) {
    $ReportPath = Join-Path (Split-Path -Parent $RepoRoot) '.local\reports\localization-static.json'
}
$ReportPath = [IO.Path]::GetFullPath($ReportPath)
if ($ReportPath -ieq $RepoRoot -or $ReportPath.StartsWith($RepoRoot + '\', [StringComparison]::OrdinalIgnoreCase)) {
    throw "ReportPath must be outside the source repository: $ReportPath"
}

$plugins = Join-Path $RepoRoot 'plugins'
$owned = @(
    'generator-forge-26.3',
    'generator-fabric-26.3',
    'generator-fabric-26.4.1',
    'generator-fabric-1.21.1',
    'mcreator-fluent'
)

# 1. Bundled plugin payloads and metadata.
foreach ($name in $owned) {
    $dir = Join-Path $plugins $name
    $descriptor = Join-Path $dir 'plugin.json'
    if (-not (Test-Path -LiteralPath $descriptor)) {
        Add-Issue "缺少内置插件描述文件：plugins/$name/plugin.json"
        continue
    }
    try { $json = Get-Content -LiteralPath $descriptor -Raw -Encoding UTF8 | ConvertFrom-Json }
    catch { Add-Issue "plugins/$name/plugin.json 不是合法 JSON"; continue }
    if ($name -ne 'mcreator-fluent') {
        if ($json.PSObject.Properties.Name -contains 'supportedversions') {
            Add-Issue "plugins/$name/plugin.json 仍声明 supportedversions"
        }
        if ($json.PSObject.Properties.Name -contains 'updateJSONURL') {
            Add-Issue "plugins/$name/plugin.json 仍包含自动更新地址 updateJSONURL"
        }
        Add-Pass "自有生成器内置元数据：$name (id=$($json.id), version=$($json.info.version))"
    } else {
        $themes = Get-ChildItem -LiteralPath (Join-Path $dir 'themes') -Directory -ErrorAction SilentlyContinue
        if (-not ($themes.Name -contains 'fluent_dark')) { Add-Issue '内置 Fluent 插件缺少 fluent_dark 主题' }
        else { Add-Pass 'Fluent Dark 主题已存在于内置主题插件' }
    }
}

foreach ($name in @('generator-forge-26.3','generator-fabric-26.3','generator-fabric-26.4.1','generator-fabric-1.21.1')) {
    $sourceRoot = Join-Path $RepoRoot "sino/plugin-sources/$name"
    if (-not (Test-Path -LiteralPath $sourceRoot)) { Add-Issue "缺少 vendored 源码：sino/plugin-sources/$name" ; continue }
    $manifests = @(Get-ChildItem -LiteralPath $sourceRoot -Recurse -File -Filter 'plugin.json' | Where-Object {
        $_.FullName -notmatch '\\(build|\.gradle|docs|tools)\\' -and $_.FullName -notmatch '\\workspacebase\\'
    })
    if ($manifests.Count -eq 0) { Add-Issue "未在源码中找到 $name 的 plugin.json" }
    foreach ($manifest in $manifests) {
        if (Select-String -LiteralPath $manifest.FullName -Pattern 'supportedversions' -Quiet) {
            Add-Issue "$(Relative $manifest.FullName) 的源码模板仍包含 supportedversions"
        }
        if (Select-String -LiteralPath $manifest.FullName -Pattern 'updateJSONURL' -Quiet) {
            Add-Issue "$(Relative $manifest.FullName) 的源码模板仍包含 updateJSONURL"
        }
    }
}

# 2. Gradle wrapper policy (strict CN, 9.9.3, no checksum).
$wrapperFiles = @(Get-ChildItem -LiteralPath $RepoRoot -Recurse -File -Filter 'gradle-wrapper.properties' | Where-Object {
    $_.FullName -notmatch '\\(\.git|\.gradle|build|\.tools|reference_resources|sino\\.vendor-tmp)\\'
})
if ($wrapperFiles.Count -lt 8) { Add-Issue "Gradle wrapper 数量异常（仅找到 $($wrapperFiles.Count) 个）" }
foreach ($file in $wrapperFiles) {
    $text = Get-Content -LiteralPath $file.FullName -Raw -Encoding UTF8
    $rel = Relative $file.FullName
    if ($text -notmatch '(?m)^distributionUrl=https\\://repo\.huaweicloud\.com/gradle/gradle-9\.9\.3-bin\.zip\s*$') {
        Add-Issue "Wrapper 未指向国内 Gradle 9.9.3：$rel"
    }
    if ($text -match '(?m)^distributionSha256Sum\s*=') { Add-Issue "Wrapper 含有 distributionSha256Sum：$rel" }
}
Add-Pass "已检查 $($wrapperFiles.Count) 个 wrapper 配置"

# 3. Build repository strictness on every Gradle file in the MCreator repository.
$gradleFiles = @(Get-ChildItem -LiteralPath $RepoRoot -Recurse -File -Include '*.gradle','*.gradle.kts' | Where-Object {
    $_.FullName -notmatch '\\(\.git|\.gradle|build|\.tools|sino\\.vendor-tmp|sino\\plugin-sources)\\' -and
    $_.FullName -notmatch '\\workspacebase\\(run|src)\\' -and
    $_.FullName -notmatch '\\REFERENCE_RESOURCES\\'
})
$bannedHosts = 'services\.gradle\.org|repo\.maven\.apache\.org|repo1\.maven\.org|plugins\.gradle\.org|maven\.fabricmc\.net|libraries\.minecraft\.net|maven\.minecraftforge\.net|maven\.neoforged\.net|files\.minecraftforge\.net|raw\.githubusercontent\.com|cache-redirector\.jetbrains\.com|sourceforge\.net|nsis\.sourceforge\.io|timestamp\.globalsign\.com|google-analytics\.com|mcreator\.net'
$bannedTokens = 'mavenCentral\s*\(|gradlePluginPortal\s*\(|mavenLocal\s*\(|https?://[^''"\s]*(?:mavenforge|neoforged|fabricmc\.net|gradle\.org|maven\.apache\.org)'
foreach ($file in $gradleFiles) {
    $rel = Relative $file.FullName
    $text = Get-Content -LiteralPath $file.FullName -Raw -Encoding UTF8
    if ($text -match $bannedHosts) { Add-Issue "Gradle 配置出现官方/外部源：$rel" }
    if ($text -match '(?im)(?:^|\s)(?:mavenCentral|gradlePluginPortal|mavenLocal)\s*\(') { Add-Issue "Gradle 配置使用官方仓库快捷方式：$rel" }
    if ($text -match '(?i)official|fallback|probe') {
        # Only flag these words in owned strict network templates, not unrelated comments in upstream build logic.
        if ($rel -match 'workspacebase/gradle/network-profile') { Add-Issue "自有网络模板仍含 official/fallback/probe：$rel" }
    }
}
Add-Pass "已扫描 $($gradleFiles.Count) 个 Gradle 构建配置文件"

# Also scan the vendored projects' own build infrastructure.
$sourceConfigs = @(Get-ChildItem -LiteralPath (Join-Path $RepoRoot 'sino/plugin-sources') -Recurse -File -Include '*.gradle','*.gradle.kts','gradle-wrapper.properties' -ErrorAction SilentlyContinue | Where-Object {
    $_.FullName -notmatch '\\(build|\.gradle|docs)\\' -and $_.FullName -notmatch '\\workspacebase\\'
})
foreach ($file in $sourceConfigs) {
    $rel = Relative $file.FullName
    $text = Get-Content -LiteralPath $file.FullName -Raw -Encoding UTF8
    if ($text -match $bannedHosts) { Add-Issue "vendored 插件工程自身构建仍用官方/外部源：$rel" }
    if ($text -match '(?im)(?:^|\s)(?:mavenCentral|gradlePluginPortal|mavenLocal)\s*\(') { Add-Issue "vendored 插件工程自身使用官方仓库快捷方式：$rel" }
}
Add-Pass "已扫描 $($sourceConfigs.Count) 个 vendored 插件工程构建配置"

# 4. Host policy markers.
$javaRoot = Join-Path $RepoRoot 'src/main/java'
$hiddenSection = Get-Content -LiteralPath (Join-Path $javaRoot 'net/mcreator/preferences/data/HiddenSection.java') -Raw -Encoding UTF8
$uiSection = Get-Content -LiteralPath (Join-Path $javaRoot 'net/mcreator/preferences/data/UISection.java') -Raw -Encoding UTF8
$hidden = Get-Content -LiteralPath (Join-Path $javaRoot 'net/mcreator/ui/dialogs/preferences/PreferencesDialog.java') -Raw -Encoding UTF8
$themeManager = Get-Content -LiteralPath (Join-Path $javaRoot 'net/mcreator/ui/laf/themes/ThemeManager.java') -Raw -Encoding UTF8
if ($hiddenSection -notmatch 'addEntry\(new StringEntry\("uiTheme", "fluent_dark"\)\)') { Add-Issue '未发现默认 UI 主题 fluent_dark' }
if ($uiSection -notmatch 'addEntry\(new LocaleEntry\("language", L10N\.DEFAULT_LANGUAGE\)') { Add-Issue '未发现默认语言 L10N.DEFAULT_LANGUAGE' }
if ($themeManager -notmatch 'DEFAULT_THEME\s*=\s*"fluent_dark"') { Add-Issue 'ThemeManager 未把 fluent_dark 设为默认/首选回退' }

# 4b. Hard privacy switches and branding markers.
$analytics = Get-Content -LiteralPath (Join-Path $javaRoot 'net/mcreator/io/net/analytics/GoogleAnalytics.java') -Raw -Encoding UTF8
$discord = Get-Content -LiteralPath (Join-Path $javaRoot 'net/mcreator/ui/component/util/DiscordClient.java') -Raw -Encoding UTF8
$webApi = Get-Content -LiteralPath (Join-Path $javaRoot 'net/mcreator/io/net/api/MCreatorNetWebAPI.java') -Raw -Encoding UTF8
$application = Get-Content -LiteralPath (Join-Path $javaRoot 'net/mcreator/ui/MCreatorApplication.java') -Raw -Encoding UTF8
$workspaceSelector = Get-Content -LiteralPath (Join-Path $javaRoot 'net/mcreator/ui/workspace/selector/WorkspaceSelector.java') -Raw -Encoding UTF8
$mainMenu = Get-Content -LiteralPath (Join-Path $javaRoot 'net/mcreator/ui/MainMenuBar.java') -Raw -Encoding UTF8
if ($analytics -notmatch 'ANALYTICS_ENABLED = false' -or $analytics -match 'google-analytics|HttpClient|HttpURLConnection|\.openConnection\(|new URL\(') { Add-Issue 'GoogleAnalytics 不是纯禁用的兼容层' }
if ($discord -match 'Discord_Initialize|Discord_UpdatePresence|java\.util\.Timer|new Thread') { Add-Issue 'DiscordClient 仍含 RPC 初始化或线程/Timer' }
if ($webApi -notmatch 'boolean initAPI\(\)\s*\{\s*(?:/\*.*?\*/\s*)?LOG\.info' -or $webApi -match 'HttpClient|HttpURLConnection|new URL\(|newSingleThreadScheduledExecutor') { Add-Issue 'MCreatorNetWebAPI 仍残留网络请求/调度代码' }
if ($application -notmatch 'isInternet = false' -or $mainMenu -match 'CheckForUpdatesAction|PluginUpdateCheckAction') { Add-Issue '应用在线状态或检查更新菜单未关闭' }
if ($workspaceSelector -match 'getModOfTheWeekData|getWebsiteNews|Desktop\.getDesktop\(\)\.browse') { Add-Issue 'WorkspaceSelector 仍含 MOTW/新闻/官网跳转' }
if ($application -notmatch '3AM·SinoMCreator') { Add-Issue '未发现 SinoMCreator 品牌常量' }
Add-Pass '已检查隐私硬关闭开关与 SinoMCreator 品牌标记'

# 4c. Local Gradle 9.9.3 host build support jars.
foreach ($jar in @('gradle-tooling-api-9.9.3.jar','gradle-core-api-9.9.3.jar','gradle-base-services-9.9.3.jar')) {
    if (-not (Test-Path -LiteralPath (Join-Path $RepoRoot "lib/$jar") -PathType Leaf)) { Add-Issue "宿主构建缺少本地依赖 lib/$jar" }
}
Add-Pass 'Gradle 9.9.3 宿主构建所需本地 jar 已就位'

# 5. Built-in bundle boundaries and metadata.
foreach ($name in @('generator-forge-26.3','generator-fabric-26.3','generator-fabric-26.4.1','generator-fabric-1.21.1')) {
    $manifest = Join-Path $RepoRoot "plugins/$name/plugin.json"
    if (Test-Path -LiteralPath $manifest) {
        $raw = Get-Content -LiteralPath $manifest -Raw -Encoding UTF8
        if ($raw -match 'supportedversions|updateJSONURL') { Add-Issue "内置插件 $name 仍声明 supportedversions/updateJSONURL" }
    }
}
$fluentManifest = Join-Path $RepoRoot 'plugins/mcreator-fluent/plugin.json'
if (Test-Path -LiteralPath $fluentManifest) {
    $raw = Get-Content -LiteralPath $fluentManifest -Raw -Encoding UTF8
    if ($raw -notmatch '"id"\s*:\s*"mcreator_fluent"') { Add-Issue 'Fluent 主题插件 id 异常' }
    if ($raw -match 'updateJSONURL') { Add-Issue 'Fluent 主题插件仍声明 updateJSONURL' }
}
$fluentThemes = @(Get-ChildItem -LiteralPath (Join-Path $RepoRoot 'plugins/mcreator-fluent') -Recurse -File -Filter 'theme.json' -ErrorAction SilentlyContinue)
if ($fluentThemes.Count -lt 1) { Add-Issue '内置 Fluent 主题插件未包含 theme.json' }
Add-Pass '已检查 5 个内置插件的元数据与 Fluent 主题资源'

$report = [ordered]@{
    checkedAt = (Get-Date).ToString('s')
    issueCount = $issues.Count
    checks = $checks
    issues = $issues
}
$jsonReport = $ReportPath
New-Item -ItemType Directory -Path (Split-Path $jsonReport -Parent) -Force | Out-Null
$report | ConvertTo-Json -Depth 5 | Set-Content -LiteralPath $jsonReport -Encoding UTF8

$checks | ForEach-Object { Write-Host "[PASS] $_" }
$issues | ForEach-Object { Write-Host "[FAIL] $_" }
Write-Host "Static verification: $($checks.Count) passed, $($issues.Count) issue(s)."
if ($issues.Count -gt 0) { exit 1 }
exit 0
