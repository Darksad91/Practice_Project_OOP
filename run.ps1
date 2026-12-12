$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$build = Join-Path $root 'out'
$sourceRoot = Join-Path $root 'src\main\java'
$sources = Get-ChildItem -Path $sourceRoot -Filter '*.java' -Recurse |
    ForEach-Object { $_.FullName }

if (-not $sources) {
    throw "Không tìm thấy mã nguồn Java trong $sourceRoot"
}

New-Item -ItemType Directory -Path $build -Force | Out-Null
& javac --release 17 -encoding UTF-8 -d $build @sources
if ($LASTEXITCODE -ne 0) {
    throw "Biên dịch thất bại với mã lỗi $LASTEXITCODE"
}

Push-Location $root
try {
    & java -cp $build oop.library.Main
    if ($LASTEXITCODE -ne 0) {
        throw "Ứng dụng kết thúc với mã lỗi $LASTEXITCODE"
    }
}
finally {
    Pop-Location
}
