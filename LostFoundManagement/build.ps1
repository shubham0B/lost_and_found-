# build.ps1 - Automated Build Script for Lost & Found Management System

Write-Host "========================================================" -ForegroundColor Cyan
Write-Host "Compiling Campus Lost & Found Management System..." -ForegroundColor Cyan
Write-Host "========================================================" -ForegroundColor Cyan

# 1. Resolve JDK / javac binary
$javacPath = "javac"
$candidatePath = "C:\Program Files\Eclipse Adoptium\jdk-25.0.2.10-hotspot\bin\javac.exe"
if (Test-Path $candidatePath) {
    $javacPath = $candidatePath
}

Write-Host "Using compiler: $javacPath"

# 2. Ensure bin directory exists
if (-not (Test-Path "bin")) {
    New-Item -ItemType Directory -Path "bin" | Out-Null
}

# 3. Collect relative paths formatted with forward slashes
$javaFiles = Get-ChildItem -Path "src" -Recurse -Filter "*.java" | ForEach-Object {
    '"' + $_.FullName.Replace('\', '/') + '"'
}
Write-Host "Found $($javaFiles.Count) Java source files to compile."

# 4. Write sources list without BOM
[System.IO.File]::WriteAllLines("$PWD/sources.txt", $javaFiles)

# 5. Execute javac
$cp = "lib/mysql-connector-j-8.3.0.jar"
& $javacPath -encoding UTF-8 -cp $cp -d bin "@sources.txt"

$exitCode = $LASTEXITCODE

if (Test-Path "sources.txt") {
    Remove-Item "sources.txt" -Force
}

if ($exitCode -eq 0) {
    Write-Host "[SUCCESS] Build completed successfully! Class files generated in bin/" -ForegroundColor Green
} else {
    Write-Host "[ERROR] Compilation failed with exit code $exitCode" -ForegroundColor Red
}

exit $exitCode
