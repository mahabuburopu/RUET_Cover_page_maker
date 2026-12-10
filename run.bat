@echo off
cd /d "%~dp0"
if not exist out_app mkdir out_app
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out_app @sources.txt
if errorlevel 1 (
    echo Compilation failed.
    pause
    exit /b 1
)
del sources.txt
xcopy /y /q resources\* out_app\ >nul
start "" javaw -cp out_app com.ruet.covergen.Main
