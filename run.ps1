$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location -Path $ScriptDir

Write-Host "Compiling Flappy Bird..." -ForegroundColor Cyan
$javaFiles = Get-ChildItem -Path "src\flappybird" -Filter "*.java" | Select-Object -ExpandProperty FullName
javac -d out $javaFiles

if ($LastExitCode -ne 0) {
    Write-Host "Compilation failed!" -ForegroundColor Red
    exit $LastExitCode
}

Write-Host "Running Flappy Bird..." -ForegroundColor Green
java -cp out flappybird.Main
