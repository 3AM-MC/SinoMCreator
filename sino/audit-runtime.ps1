param()
# Static audit of the five runtime plugin directories and their vendored build inputs.
$ErrorActionPreference = 'Stop'
$sino = $PSScriptRoot
$branch = Split-Path -Parent $sino
$plugins = Join-Path $branch 'plugins'
$sources = Join-Path $sino 'plugin-sources'
$ids = @('generator-forge-26.3','generator-fabric-26.3','generator-fabric-26.4.1','generator-fabric-1.21.1','mcreator-fluent')
$generators = $ids[0..3]
$forbidden = 'maven\.fabricmc\.net|repo\.maven\.apache\.org|mavenCentral\(\)|plugins\.gradle\.org|gradlePluginPortal\(\)|maven\.minecraftforge\.net|maven\.neoforged\.net|services\.gradle\.org|libraries\.minecraft\.net|repo1\.maven\.org|plugins-artifacts\.gradle\.org'
$failures = [System.Collections.Generic.List[string]]::new()
function Read-JsonFile([string]$Path) {
    Get-Content -LiteralPath $Path -Raw -Encoding UTF8 | ConvertFrom-Json
}
function Has-JsonKey($Object, [string]$Key) {
    if ($null -eq $Object) { return $false }
    if ($Object -is [pscustomobject]) {
        foreach ($p in $Object.PSObject.Properties) {
            if ($p.Name -ieq $Key) { return $true }
            if (Has-JsonKey $p.Value $Key) { return $true }
        }
    } elseif ($Object -is [System.Collections.IEnumerable] -and $Object -isnot [string]) {
        foreach ($item in $Object) { if (Has-JsonKey $item $Key) { return $true } }
    }
    return $false
}
$summary = @()
foreach ($id in $ids) {
    $dir = Join-Path $plugins $id
    $jsonPath = Join-Path $dir 'plugin.json'
    if (-not (Test-Path -LiteralPath $jsonPath -PathType Leaf)) { $failures.Add("Missing $jsonPath"); continue }
    try { $json = Read-JsonFile $jsonPath } catch { $failures.Add("Invalid JSON $jsonPath : $_"); continue }
    $files = @(Get-ChildItem -LiteralPath $dir -Recurse -Force -File)
    $bytes = [long](($files | Measure-Object Length -Sum).Sum)
    $expectedId = if ($id -eq 'mcreator-fluent') { 'mcreator_fluent' } else { $id }
    if ($json.id -ne $expectedId -or [string]::IsNullOrWhiteSpace($json.info.version)) { $failures.Add("Bad id/version in $jsonPath") }
    if (-not (Test-Path -LiteralPath (Join-Path $dir 'LICENSE') -PathType Leaf)) { $failures.Add("Missing LICENSE in $dir") }
    if ($generators -contains $id) {
        $jsonFiles = @($files | Where-Object Name -eq 'plugin.json')
        foreach ($jf in $jsonFiles) {
            try { $doc = Read-JsonFile $jf.FullName } catch { $failures.Add("Invalid JSON $($jf.FullName): $_"); continue }
            foreach ($key in @('supportedversions','updateJSONURL')) {
                if (Has-JsonKey $doc $key) { $failures.Add("Forbidden key $key in $($jf.FullName)") }
            }
        }
        $wb = @(Get-ChildItem -LiteralPath (Join-Path $sources $id) -Recurse -Directory -Filter workspacebase | Where-Object FullName -match '\\src\\main\\resources\\')
        if ($wb.Count -ne 1) { $failures.Add("Expected one vendored workspacebase for $id, got $($wb.Count)") }
        else {
            $rtCandidates = @($files | Where-Object FullName -match '\\workspacebase\\')
            $rtRoot = (Get-ChildItem -LiteralPath $dir -Recurse -Directory -Filter workspacebase | Where-Object { (Test-Path -LiteralPath (Join-Path $_.FullName 'build.gradle')) } | Select-Object -First 1)
            if ($null -eq $rtRoot) { $failures.Add("Missing runtime workspacebase for $id") }
            else {
                $srcRoot = $wb[0].FullName
                $rtRootPath = $rtRoot.FullName
                $srcFiles = @{}; Get-ChildItem -LiteralPath $srcRoot -Recurse -Force -File | ForEach-Object { $srcFiles[$_.FullName.Substring($srcRoot.Length + 1)] = (Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash }
                $rtFiles = @{}; Get-ChildItem -LiteralPath $rtRootPath -Recurse -Force -File | ForEach-Object { $rtFiles[$_.FullName.Substring($rtRootPath.Length + 1)] = (Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash }
                foreach ($rel in $srcFiles.Keys) { if (-not $rtFiles.ContainsKey($rel) -or $rtFiles[$rel] -ne $srcFiles[$rel]) { $failures.Add("workspacebase mismatch $id : $rel") } }
                foreach ($rel in $rtFiles.Keys) { if (-not $srcFiles.ContainsKey($rel)) { $failures.Add("workspacebase extra $id : $rel") } }
            }
        }
    }
    $summary += [pscustomobject]@{ id = $json.id; version = $json.info.version; files = $files.Count; bytes = $bytes }
}
$scanRoots = @($plugins, $sources)
$scanPatterns = @('*.gradle','gradle-wrapper.properties','*.ps1')
foreach ($scanRoot in $scanRoots) {
    foreach ($pattern in $scanPatterns) {
        foreach ($file in Get-ChildItem -LiteralPath $scanRoot -Recurse -Force -File -Filter $pattern -ErrorAction SilentlyContinue) {
            if ($file.FullName -notmatch '\\workspacebase\\|\\gradle\\network-profile[^\\]*\.gradle$|\\build\.gradle$|\\settings\.gradle$|gradle-wrapper\.properties$|\\gradlew-offline\.ps1$') { continue }
            $hits = @(Select-String -LiteralPath $file.FullName -Pattern $forbidden)
            if ($hits.Count -gt 0) { $failures.Add("Forbidden repo reference in $($file.FullName) : $($hits[0].LineNumber)") }
        }
    }
}
$wrappers = @(Get-ChildItem -LiteralPath $sources -Recurse -Force -File -Filter 'gradle-wrapper.properties' | Where-Object FullName -notmatch '\\build\\|\\.gradle\\')
foreach ($w in $wrappers) {
    $text = Get-Content -LiteralPath $w.FullName -Raw
    if ($text -notmatch 'distributionUrl=https\\://repo\.huaweicloud\.com/gradle/gradle-9\.9\.3-bin\.zip' -or $text -match 'distributionSha256Sum') { $failures.Add("Bad wrapper $($w.FullName)") }
}
$summary | ConvertTo-Json -Compress
Write-Output ("Wrapper properties checked: {0}" -f $wrappers.Count)
if ($failures.Count -gt 0) { $failures | ForEach-Object { Write-Output "FAIL: $_" }; exit 1 }
Write-Output 'AUDIT OK'
exit 0
