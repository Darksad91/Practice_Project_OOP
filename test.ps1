$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$build = Join-Path $root 'out-test'
$mainSources = Get-ChildItem -Path (Join-Path $root 'src\main\java') `
    -Filter '*.java' -Recurse | ForEach-Object { $_.FullName }
$testSources = Get-ChildItem -Path (Join-Path $root 'src\test\java') `
    -Filter '*.java' -Recurse | ForEach-Object { $_.FullName }
$sources = @($mainSources) + @($testSources)

New-Item -ItemType Directory -Path $build -Force | Out-Null
& javac --release 17 -encoding UTF-8 -d $build @sources
if ($LASTEXITCODE -ne 0) {
    throw "Biên dịch kiểm thử thất bại với mã lỗi $LASTEXITCODE"
}

& java -ea -cp $build oop.library.LibraryAcceptanceTest
if ($LASTEXITCODE -ne 0) {
    throw "Kiểm thử thất bại với mã lỗi $LASTEXITCODE"
}
