@echo off
cd /d "%~dp0"
echo Compiling Flappy Bird...
javac -d out src\flappybird\*.java
if %ERRORLEVEL% neq 0 (
    echo Compilation failed!
    pause
    exit /b %ERRORLEVEL%
)

echo Running Flappy Bird...
java -cp out flappybird.Main
