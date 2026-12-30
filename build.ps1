# Compiles both mods:
#   src\superweapons\       -> "Superweapons Arsenal\jars\Superweapons.jar"
#   src\weird-and-wicked\   -> "Weird and Wicked Arsenal\jars\WeirdAndWicked.jar"
# Each mod is compiled on its own, so neither can end up depending on the other.
#
# Usage (PowerShell):  .\build.ps1 -StarsectorDir "C:\Program Files (x86)\Fractal Softworks\Starsector"
#
# LazyLib, MagicLib and GraphicsLib must be installed in the game's mods folder.
# Needs a JDK (javac + jar) on PATH. Starsector 0.98a runs on Java 17.
param(
    [Parameter(Mandatory = $true)][string]$StarsectorDir,
    [string]$JavaRelease = "17"
)
$ErrorActionPreference = "Stop"

$Root = $PSScriptRoot
$Core = Join-Path $StarsectorDir "starsector-core"
if (-not (Test-Path (Join-Path $Core "starfarer.api.jar"))) { throw "starfarer.api.jar not found in $Core" }

$jars = @(Get-ChildItem (Join-Path $Core "*.jar")) +
        @(foreach ($lib in "LazyLib", "MagicLib", "GraphicsLib") { Get-ChildItem (Join-Path $StarsectorDir "mods\$lib\jars\*.jar") })
# Only the game and the three declared dependencies, so the build cannot pick up
# a class from some other installed mod that players will not have.
$cp = ($jars | ForEach-Object { $_.FullName }) -join ";"

function Build-Mod([string]$Source, [string]$ModFolder, [string]$JarName) {
    $src = Join-Path $Root "src\$Source"
    $mod = Join-Path $Root $ModFolder
    $out = Join-Path $Root "build\$Source\classes"
    $list = Join-Path $Root "build\$Source\sources.txt"
    if (Test-Path $out) { Remove-Item $out -Recurse -Force }
    New-Item -ItemType Directory -Force $out | Out-Null
    Get-ChildItem $src -Recurse -Filter *.java | ForEach-Object { '"' + ($_.FullName -replace '\\','/') + '"' } | Set-Content $list

    # -sourcepath keeps javac from compiling the .java files some library jars ship (GraphicsLib, LazyLib).
    & javac --release $JavaRelease -encoding UTF-8 -sourcepath $src -cp $cp -d $out "@$list"
    if ($LASTEXITCODE -ne 0) { throw "javac failed for $ModFolder" }
    New-Item -ItemType Directory -Force (Join-Path $mod "jars") | Out-Null
    & jar cf (Join-Path $mod "jars\$JarName") -C $out .
    if ($LASTEXITCODE -ne 0) { throw "jar failed for $ModFolder" }
    Write-Host "Built $mod\jars\$JarName"
}

Build-Mod "superweapons" "Superweapons Arsenal" "Superweapons.jar"
Build-Mod "weird-and-wicked" "Weird and Wicked Arsenal" "WeirdAndWicked.jar"
