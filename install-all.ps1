# Installs the newest all-in-one giants jar (all the giants in one jar) into Minecraft.
# It takes out the single giant jars, because the all-in-one jar has them inside.
# Run it from anywhere: powershell -ExecutionPolicy Bypass -File C:\Users\jeria\Hollowbell\install-all.ps1
# -MinecraftDir: another Minecraft folder. -NoUpdate: leave this repo as it is (no git fetch, checkout or pull).
param([string]$MinecraftDir = (Join-Path $env:APPDATA '.minecraft'), [switch]$NoUpdate)
$ErrorActionPreference = 'Stop'
$repo = $PSScriptRoot
$branch = 'claude/amazing-faraday-iutdpo'
$mc = $MinecraftDir
$targets = @((Join-Path $mc 'mods'), (Join-Path $mc 'mountain-server\mods'))

if (-not $NoUpdate) {
    git -C $repo fetch origin $branch | Out-Host
    git -C $repo checkout $branch | Out-Host
    git -C $repo pull --ff-only origin $branch | Out-Host
}

# The all-in-one jar lives on the repo's GitHub Releases page (it's too big to keep in git).
# Download the newest one with gh (uses this PC's GitHub sign-in); fall back to an old copy in release\.
$cache = Join-Path $repo 'release\download'
New-Item -ItemType Directory -Force $cache | Out-Null
Get-ChildItem $cache -Filter 'giants-all-*.jar' -ErrorAction SilentlyContinue | Remove-Item -Confirm:$false
$tag = $null
try { $tag = ((gh release list -R Mrkillz95/hollowbell --limit 50 --json tagName | Out-String | ConvertFrom-Json) |
        Where-Object { $_.tagName -like 'all-in-one-*' } | Sort-Object { [version]($_.tagName -replace '^all-in-one-', '') } |
        Select-Object -Last 1).tagName } catch { }
if ($tag) {
    gh release download $tag -R Mrkillz95/hollowbell -D $cache -p 'giants-all-*.jar' --clobber | Out-Host
}
$jar = @(Get-ChildItem $cache, (Join-Path $repo 'release') -Filter 'giants-all-*.jar' -ErrorAction SilentlyContinue) |
    Sort-Object { [version]($_.BaseName -replace '^giants-all-', '') } | Select-Object -Last 1
if (-not $jar) { Write-Host 'Could not download the all-in-one jar. Check you are online and signed in (gh auth status).'; exit 1 }
# (a broken or cut-short download is not a whole jar: check it before anything old is taken out)
Add-Type -AssemblyName System.IO.Compression.FileSystem
$whole = $false
try {
    $zip = [IO.Compression.ZipFile]::OpenRead($jar.FullName)
    $whole = $null -ne $zip.GetEntry('fabric.mod.json')
    $zip.Dispose()
} catch {
    Write-Host "Could not open $($jar.Name): $($_.Exception.Message)"
}
if (-not $whole) { Write-Host "$($jar.Name) is broken. Nothing was changed; run this again."; exit 1 }

$singles = @('jj_giants-*.jar', 'pitchgut-*.jar', 'furrowmaw-*.jar', 'fire-ice-cerberus-*.jar', 'hollowbell-*.jar',
    'lanternwillow-*.jar', 'wreckback-*.jar', 'swarmforge-*.jar', 'gloamwick-*.jar', 'hearthstride-*.jar',
    'tickmoor-*.jar', 'grinmask-*.jar')
foreach ($t in $targets) {
    if (-not (Test-Path $t)) { continue }
    # (copied in beside the old jars first; only then do the old ones go and the new one take its name)
    $part = Join-Path $t "$($jar.Name).part"
    Copy-Item $jar.FullName $part -Force
    if ((Get-Item $part).Length -ne $jar.Length) {
        Remove-Item $part -Force
        Write-Host "Could not copy $($jar.Name) into $t. Nothing there was changed."
        continue
    }
    foreach ($f in $singles) { Get-ChildItem $t -Filter $f | Remove-Item -Confirm:$false }
    Get-ChildItem $t -Filter 'giants-all-*.jar' | Remove-Item -Confirm:$false
    Move-Item $part (Join-Path $t $jar.Name) -Force
    Write-Host "Installed $($jar.Name) in $t"
}
$readme = Join-Path $repo 'release\Giants All-in-one README.md'
if (Test-Path $readme) { Copy-Item $readme (Join-Path $mc 'mods') -Force }
Write-Host 'Done. Open the launcher, pick fabric-loader-0.19.5-1.21.1 and press Play.'
