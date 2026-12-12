$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$build = Join-Path $root 'out'
$sourceRoot = Join-Path $root 'src\main\java'
$sources = Get-ChildItem -Path $sourceRoot -Filter '*.java' -Recurse |
    ForEach-Object { $_.FullName }

New-Item -ItemType Directory -Path $build -Force | Out-Null
& javac --release 17 -encoding UTF-8 -d $build @sources
if ($LASTEXITCODE -ne 0) {
    throw "Biên dịch thất bại với mã lỗi $LASTEXITCODE"
}

Push-Location $root
$pageText = (& $env:ComSpec /c chcp | Out-String).Trim()
if ($pageText -notmatch '(\d+)\s*$') {
    Pop-Location
    throw "Unable to determine the current console code page."
}
$previousCodePage = $Matches[1]
$previousOutputEncoding = [Console]::OutputEncoding
$previousInputEncoding = [Console]::InputEncoding
try {
    & $env:ComSpec /c 'chcp 65001 >nul'
    [Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false)
    [Console]::InputEncoding = [System.Text.UTF8Encoding]::new($false)
    & java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' '-Dstdin.encoding=UTF-8' `
        -cp $build oop.library.ConsoleMain
    if ($LASTEXITCODE -ne 0) {
        throw "Ứng dụng console kết thúc với mã lỗi $LASTEXITCODE"
    }
}
finally {
    [Console]::OutputEncoding = $previousOutputEncoding
    [Console]::InputEncoding = $previousInputEncoding
    & $env:ComSpec /c "chcp $previousCodePage >nul"
    Pop-Location
}
