#Requires -Version 5.1
<#
.SYNOPSIS
    Regenerates minecraft-src/ (decompiled Minecraft 1.8.9 with MCP names).

.DESCRIPTION
    Two steps, both offline:
      1. remap the obfuscated vanilla client jar to MCP names (SpecialSource + notch-mcp.srg);
      2. decompile the result with CFR.

    Inputs are taken from a Prism Launcher installation and the tool jars kept in docs/tools.
#>
param(
    [string]$PrismLibraries = 'D:\Minecraft\PrismLauncher\libraries',
    [string]$McpSrg = "$env:USERPROFILE\.gradle\caches\minecraft\de\oceanlabs\mcp\mcp_stable\22\srgs\notch-mcp.srg",
    [string]$Cfr = 'F:\Download\cfr-0.152.jar'
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)   # docs/tools -> project root
$work = Join-Path $root 'build\mcp-src'
New-Item -ItemType Directory -Force -Path $work | Out-Null

$java8 = 'C:\Program Files\Eclipse Adoptium\jdk-8.0.502.7-hotspot\bin\java.exe'
if (-not (Test-Path $java8)) { throw "Java 8 not found: $java8" }
if (-not (Test-Path $Cfr)) { throw "CFR not found: $Cfr (download cfr-0.152.jar)" }

$vanilla = Join-Path $PrismLibraries 'com\mojang\minecraft\1.8.9\minecraft-1.8.9-client.jar'
if (-not (Test-Path $vanilla)) { throw "vanilla client jar not found: $vanilla" }
# The srg shipped with the project is preferred: the Gradle cache path is machine specific.
$projectSrg = Join-Path $root 'tools\notch-mcp.srg'
if (Test-Path $projectSrg) { $McpSrg = $projectSrg }
if (-not (Test-Path $McpSrg)) { throw "MCP srg not found: $McpSrg" }

$mcpJar = Join-Path $work 'minecraft-1.8.9-mcp.jar'
Write-Host 'Remapping to MCP names...'
& $java8 -cp ((Get-ChildItem (Join-Path $root 'tools') -Filter '*.jar' | ForEach-Object { $_.FullName }) -join ';') `
    net.md_5.specialsource.SpecialSource --in-jar $vanilla --out-jar $mcpJar --srg-in $McpSrg
if ($LASTEXITCODE -ne 0) { throw "remap failed ($LASTEXITCODE)" }

$out = Join-Path $root 'minecraft-src'
Remove-Item $out -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $out | Out-Null
Write-Host 'Decompiling with CFR (a few minutes)...'
& $java8 -Xmx3G -jar $Cfr $mcpJar --outputdir $out --silent true
if ($LASTEXITCODE -ne 0) { throw "decompile failed ($LASTEXITCODE)" }

$count = (Get-ChildItem $out -Recurse -Filter *.java | Measure-Object).Count
Write-Host "done: $count java files in $out"
