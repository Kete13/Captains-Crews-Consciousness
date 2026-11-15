# Clean build of HeroHulls.jar. Run from PowerShell:  .\build.ps1
# Optional: .\build.ps1 -Core "D:\Games\Starsector\starsector-core"
param([string]$Core = "C:\Program Files (x86)\Fractal Softworks\Starsector\starsector-core", [string]$LunaJar = "")
Set-Location $PSScriptRoot
if (-not (Test-Path "$Core\starfarer.api.jar")) { Write-Host "Cannot find starfarer.api.jar in $Core . Pass -Core with your starsector-core path."; exit 1 }
if (-not $LunaJar) { $LunaJar = Join-Path $Core "..\mods\LunaLib\jars\LunaLib.jar" }
if (-not (Test-Path $LunaJar)) { Write-Host "Pass -LunaJar with your LunaLib.jar path for compilation."; exit 1 }
# Delete everything from earlier builds so no stale class or jar can survive.
if (Test-Path build) { Remove-Item -Recurse -Force build }
if (Test-Path jars\HeroHulls.jar) { Remove-Item -Force jars\HeroHulls.jar }
New-Item -ItemType Directory -Force build\classes | Out-Null
New-Item -ItemType Directory -Force jars | Out-Null
Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { (Resolve-Path -Relative $_.FullName).Replace('\','/') } | Out-File -Encoding ascii build\sources.txt
javac -Xlint:-options -source 8 -target 8 -cp "$Core\*;$LunaJar" -d build\classes "@build/sources.txt"
if ($LASTEXITCODE -ne 0) { Write-Host "COMPILE FAILED. jars\HeroHulls.jar was not created."; exit 1 }
jar cf jars\HeroHulls.jar -C build\classes .
if ($LASTEXITCODE -ne 0) { Write-Host "JAR FAILED."; exit 1 }
Remove-Item -Recurse -Force build
Write-Host "Built jars\HeroHulls.jar at" (Get-Item jars\HeroHulls.jar).LastWriteTime
