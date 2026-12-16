param(
    [string]$Version = "26.3-1.0.0-port.1",
    [string]$MinecraftDir = "D:\minecraft\.minecraft",
    [string]$NeoForgeVersion = "26.3",
    [string]$NeoForgeFullVersion = "26.3.0.118",
    [string]$LibXJar = "",
    [string]$JeiJar = "",
    [string]$CuriosJar = "",
    [string]$Jdk = ""
)

$ErrorActionPreference = "Stop"
$root = $PSScriptRoot

if (-not $Jdk) {
    $bundled = Get-ChildItem "$root\tools\jdk" -Directory -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($bundled) { $Jdk = $bundled.FullName } elseif ($env:JAVA_HOME) { $Jdk = $env:JAVA_HOME }
    else { throw "JDK 25 not found. Pass -Jdk <path>." }
}
$javac = Join-Path $Jdk "bin\javac.exe"
$jarTool = Join-Path $Jdk "bin\jar.exe"

if (-not $LibXJar) { throw "Pass -LibXJar <path to LibX-26.3-9.0.0.jar>." }
if (-not (Test-Path $LibXJar)) { throw "LibX jar not found: $LibXJar" }

# 可选联动（Curios / JEI）只在编译期需要对应 API：优先用显式参数，
# 其次在 libs\ 与 26.3 客户端 mods 目录里按文件名自动查找。
function Resolve-OptionalJar([string]$Explicit, [string]$Pattern, [string]$ParamName) {
    if ($Explicit) {
        if (-not (Test-Path -LiteralPath $Explicit)) { throw "$ParamName jar not found: $Explicit" }
        return (Resolve-Path -LiteralPath $Explicit).Path
    }
    $candidates = @()
    foreach ($dir in @((Join-Path $root "libs"), (Join-Path $MinecraftDir "versions\neoforge-$NeoForgeFullVersion\mods"), (Join-Path $MinecraftDir "versions\$NeoForgeVersion\mods"))) {
        if (Test-Path -LiteralPath $dir) {
            $candidates += Get-ChildItem -LiteralPath $dir -File -Filter "*.jar" -ErrorAction SilentlyContinue |
                Where-Object { $_.Name -match $Pattern -and $_.Name -notmatch '-sources\.jar$' }
        }
    }
    if ($candidates.Count -eq 0) {
        throw "Pass -$ParamName <path to optional dependency jar> (or place it in libs\)."
    }
    return $candidates[0].FullName
}
$JeiJar = Resolve-OptionalJar $JeiJar '(?i)jei.*\.jar$' 'JeiJar'
$CuriosJar = Resolve-OptionalJar $CuriosJar '(?i)curios.*\.jar$' 'CuriosJar'

$gameJar = Join-Path $MinecraftDir "versions\$NeoForgeVersion\$NeoForgeVersion.jar"
if (-not (Test-Path $gameJar)) { throw "Minecraft/NeoForge version jar not found: $gameJar" }

# Classpath: game jar + NeoForge universal + all Maven libraries + LibX
$cp = New-Object System.Collections.Generic.List[string]
# Prefer the NeoForge-patched client jar so patched methods such as
# ArgumentTypeInfos.registerByClass are visible at compile time.
$patched = Join-Path $MinecraftDir "libraries\net\neoforged\minecraft-client-patched\$NeoForgeFullVersion\minecraft-client-patched-$NeoForgeFullVersion.jar"
if (Test-Path $patched) { $cp.Add($patched) }
$cp.Add($gameJar)
$universal = Join-Path $MinecraftDir "libraries\net\neoforged\neoforge\$NeoForgeFullVersion\neoforge-$NeoForgeFullVersion-universal.jar"
if (Test-Path $universal) { $cp.Add($universal) }
Get-ChildItem (Join-Path $MinecraftDir "libraries") -Recurse -Filter *.jar -ErrorAction SilentlyContinue |
    ForEach-Object {
        if (($_.FullName -ne $gameJar) -and ($_.FullName -ne $patched) -and ($_.FullName -notmatch '\\26\.[0-9]+([\.\\-])') -and ($_.FullName -notmatch '\\minecraft-server-patched\\') -and ($_.FullName -notmatch '\\minecraft-client-patched\\') -and ($_.FullName -notmatch '\\fancymodloader\\loader\\1[01]\.')) {
            $cp.Add($_.FullName)
        }
    }
$cp.Add((Resolve-Path $LibXJar).Path)
$cp.Add($JeiJar)
$cp.Add($CuriosJar)

$sources = Get-ChildItem "$root\src" -Recurse -Filter *.java | ForEach-Object {
    $_.FullName.Replace($root + "\", "") -replace "\\", "/"
}

$build = "$root\build"
Remove-Item $build -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $build | Out-Null

$enc = New-Object System.Text.UTF8Encoding($false)
$argsFile = "$root\build.args"
$srcFile = "$root\build.sources"
$cpArgs = ($cp | ForEach-Object { $_ -replace '\\', '/' }) -join ";"
$outDir = $build -replace '\\', '/'
[IO.File]::WriteAllText($argsFile, ('-cp "' + $cpArgs + '"' + "`r`n-encoding UTF-8`r`n-d " + $outDir + "`r`n"), $enc)
[IO.File]::WriteAllText($srcFile, (($sources -join "`r`n") + "`r`n"), $enc)

Write-Host "Compiling ($Version) ... (JEI: $JeiJar; Curios: $CuriosJar)"
Push-Location $root
$oldEap = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
& $javac '-J-Duser.language=en' '-J-Duser.country=US' "@$argsFile" "-Xmaxerrs" "500" "@$srcFile" 2>&1 | ForEach-Object { Write-Host $_ }
$code = $LASTEXITCODE
$ErrorActionPreference = $oldEap
Pop-Location
if ($code -ne 0) { throw "compile failed ($code)" }

# sync version into the shipped toml
$toml = "$root\res\META-INF\neoforge.mods.toml"
$tomlText = [IO.File]::ReadAllText($toml)
$tomlText = $tomlText -replace '(?m)^version = "[^"]*"', "version = `"$Version`""
[IO.File]::WriteAllText($toml, $tomlText, $enc)

Write-Host "Packaging ..."
$stage = "$root\stage"
Remove-Item $stage -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $stage | Out-Null
Copy-Item "$build\*" $stage -Recurse -Force
Copy-Item "$root\res\*" $stage -Recurse -Force
New-Item -ItemType Directory -Force -Path "$stage\META-INF" | Out-Null
Copy-Item "$root\LICENSE" "$stage\META-INF\LICENSE" -Force
Copy-Item "$root\NOTICE" "$stage\META-INF\NOTICE" -Force
Copy-Item "$root\THIRD-PARTY-NOTICES.md" "$stage\META-INF\THIRD-PARTY-NOTICES.md" -Force

New-Item -ItemType Directory -Force -Path "$root\dist" | Out-Null
$out = "$root\dist\ReBongo-$Version.jar"
Remove-Item $out -Force -ErrorAction SilentlyContinue
& $jarTool --create --file $out -C $stage .
if ($LASTEXITCODE -ne 0) { throw "jar failed" }

Remove-Item $argsFile, $srcFile -Force -ErrorAction SilentlyContinue
Write-Host "Built: $out"
