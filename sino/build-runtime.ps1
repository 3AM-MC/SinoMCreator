param(
    [string]$JdkHome = $env:SINO_JDK_HOME,
    [string]$GradleBat = $env:SINO_GRADLE_BAT,
    [string]$GradleUserHome = '',
    [string]$LogsRoot = '',
    [string]$BuildWorkRoot = '',
    [switch]$SkipBuild
)
# Rebuilds local copies of the five vendored plugin projects with Gradle 9.9.3 / JDK 25,
# then expands their fresh archives into branch-2026.3\plugins\<id>. All builds are offline.
# Caches, intermediate build trees and logs live under the workspace-level .local\ folder,
# never under the source repository. --clean is not run against vendored source in place.
# Usage: pwsh -NoProfile -File .\build-runtime.ps1
$ErrorActionPreference = 'Stop'
$branchRoot = Split-Path -Parent $PSScriptRoot
$workspaceRoot = Split-Path -Parent $branchRoot
if ([string]::IsNullOrWhiteSpace($JdkHome)) { $JdkHome = $env:JAVA_HOME }
if ([string]::IsNullOrWhiteSpace($GradleBat)) { $GradleBat = $env:GRADLE_BAT }
if ([string]::IsNullOrWhiteSpace($JdkHome)) { throw 'Set SINO_JDK_HOME (or JAVA_HOME) or pass -JdkHome.' }
if ([string]::IsNullOrWhiteSpace($GradleBat)) { throw 'Set SINO_GRADLE_BAT or pass -GradleBat.' }
$defaultLocalRoot = Join-Path $workspaceRoot '.local'
if ([string]::IsNullOrWhiteSpace($GradleUserHome)) { $GradleUserHome = Join-Path $defaultLocalRoot 'gradle-user-home' }
if ([string]::IsNullOrWhiteSpace($LogsRoot)) { $LogsRoot = Join-Path $defaultLocalRoot 'build-logs' }
if ([string]::IsNullOrWhiteSpace($BuildWorkRoot)) { $BuildWorkRoot = Join-Path $defaultLocalRoot 'build-work' }
function Assert-OutsideSourceRepo([string]$Path, [string]$Label) {
    $full = [IO.Path]::GetFullPath($Path).TrimEnd('\')
    $repo = [IO.Path]::GetFullPath($branchRoot).TrimEnd('\')
    if ($full -ieq $repo -or $full.StartsWith($repo + '\', [StringComparison]::OrdinalIgnoreCase)) {
        throw "$Label must be outside the source repository: $full"
    }
    return $full
}
$GradleUserHome = Assert-OutsideSourceRepo $GradleUserHome 'GradleUserHome'
$logsRoot = Assert-OutsideSourceRepo $LogsRoot 'LogsRoot'
$buildWorkRoot = Assert-OutsideSourceRepo $BuildWorkRoot 'BuildWorkRoot'
$sourcesRoot = Join-Path $PSScriptRoot 'plugin-sources'
$pluginsRoot = Join-Path $branchRoot 'plugins'
$projects = @(
    @{ Id = 'generator-forge-26.3'; Archive = 'build\dist\generator-forge-26.3.zip' },
    @{ Id = 'generator-fabric-26.3'; Archive = 'build\libs\generator-fabric-26.3.zip' },
    @{ Id = 'generator-fabric-26.4.1'; Archive = 'build\libs\generator-fabric-26.4.1.zip' },
    @{ Id = 'generator-fabric-1.21.1'; Archive = 'build\dist\generator-fabric-1.21.1.zip' },
    @{ Id = 'mcreator-fluent'; Archive = 'build\libs\mcreator_fluent-2026.zip' }
)
if (-not (Test-Path -LiteralPath $GradleBat -PathType Leaf)) { throw "Gradle launcher not found: $GradleBat" }
if (-not (Test-Path -LiteralPath (Join-Path $JdkHome 'bin\java.exe') -PathType Leaf)) { throw "JDK 25 not found: $JdkHome" }
New-Item -ItemType Directory -Force -Path $logsRoot, $GradleUserHome, $buildWorkRoot, $pluginsRoot | Out-Null
$env:JAVA_HOME = $JdkHome
$env:GRADLE_USER_HOME = $GradleUserHome
if (-not $SkipBuild) {
    foreach ($project in $projects) {
        $id = $project.Id
        $sourceDir = Join-Path $sourcesRoot $id
        $workDir = Join-Path $buildWorkRoot $id
        if (-not (Test-Path -LiteralPath (Join-Path $sourceDir 'build.gradle') -PathType Leaf)) {
            throw "Vendored plugin source not found: $sourceDir"
        }
        if (Test-Path -LiteralPath $workDir) { Remove-Item -LiteralPath $workDir -Recurse -Force }
        New-Item -ItemType Directory -Path $workDir -Force | Out-Null
        # Build a disposable local copy, so Gradle project caches and output trees
        # never appear inside branch-2026.3 or beside the tracked vendored sources.
        Get-ChildItem -LiteralPath $sourceDir -Force | Where-Object { $_.Name -notin @('.git', '.gradle', 'build') } | ForEach-Object {
            Copy-Item -LiteralPath $_.FullName -Destination $workDir -Recurse -Force
        }
        $arguments = @('-p', $workDir, 'clean', 'build', '--offline', '--no-daemon', '--console=plain')
        if ($id -eq 'generator-fabric-1.21.1') {
            # Its build compiles against MCreator's lib/*.jar only; no source there is changed.
            $arguments += ('-Pmcreator_path=' + ($branchRoot -replace '\\', '/'))
        }
        Write-Host "===== Building $id ====="
        & $GradleBat @arguments 2>&1 | Tee-Object -FilePath (Join-Path $logsRoot ($id + '.log')) | Select-Object -Last 16
        if ($LASTEXITCODE -ne 0) { throw "Gradle build failed for $id (exit $LASTEXITCODE)" }
    }
}
# All expand targets are fixed, checked children of branch-2026.3\plugins.
Add-Type -AssemblyName System.IO.Compression.FileSystem
$resolvedPluginsRoot = (Resolve-Path -LiteralPath $pluginsRoot).Path.TrimEnd('\')
foreach ($project in $projects) {
    $id = $project.Id
    $archive = Join-Path (Join-Path $buildWorkRoot $id) $project.Archive
    if (-not (Test-Path -LiteralPath $archive -PathType Leaf)) { throw "Built archive not found: $archive" }
    $destination = [IO.Path]::GetFullPath((Join-Path $resolvedPluginsRoot $id))
    if ((Split-Path -Parent $destination) -ne $resolvedPluginsRoot -or (Split-Path -Leaf $destination) -ne $id) {
        throw "Refusing to replace unexpected path: $destination"
    }
    if (Test-Path -LiteralPath $destination) { Remove-Item -LiteralPath $destination -Recurse -Force }
    [IO.Compression.ZipFile]::ExtractToDirectory($archive, $destination)
    $size = (Get-ChildItem -LiteralPath $destination -Recurse -File | Measure-Object -Property Length -Sum).Sum
    Write-Host ("Expanded {0} -> {1} ({2} bytes)" -f (Split-Path -Leaf $archive), $destination, $size)
}
