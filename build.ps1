# Compiles src\ into "Superweapons Arsenal\jars\Superweapons.jar".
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
$Mod  = Join-Path $Root "Superweapons Arsenal"
$Out  = Join-Path $Root "build\classes"
$Core = Join-Path $StarsectorDir "starsector-core"
if (-not (Test-Path (Join-Path $Core "starfarer.api.jar"))) { throw "starfarer.api.jar not found in $Core" }

$jars = @(Get-ChildItem (Join-Path $Core "*.jar")) +
        @(foreach ($lib in "LazyLib", "MagicLib", "GraphicsLib") { Get-ChildItem (Join-Path $StarsectorDir "mods\$lib\jars\*.jar") })
# Only the game and the three declared dependencies, so the build cannot pick up
# a class from some other installed mod that players will not have.
$cp = ($jars | ForEach-Object { $_.FullName }) -join ";"

if (Test-Path $Out) { Remove-Item $Out -Recurse -Force }
New-Item -ItemType Directory -Force $Out | Out-Null
$sources = Join-Path $Root "build\sources.txt"
Get-ChildItem (Join-Path $Root "src") -Recurse -Filter *.java | ForEach-Object { '"' + ($_.FullName -replace '\\','/') + '"' } | Set-Content $sources

# -sourcepath keeps javac from compiling the .java files some library jars ship (GraphicsLib, LazyLib).
& javac --release $JavaRelease -encoding UTF-8 -sourcepath (Join-Path $Root "src") -cp $cp -d $Out "@$sources"
if ($LASTEXITCODE -ne 0) { throw "javac failed" }
New-Item -ItemType Directory -Force (Join-Path $Mod "jars") | Out-Null
& jar cf (Join-Path $Mod "jars\Superweapons.jar") -C $Out .
if ($LASTEXITCODE -ne 0) { throw "jar failed" }
Write-Host "Built $Mod\jars\Superweapons.jar"
