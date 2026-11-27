@echo off
rem Compila o projeto em out\
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > out\fontes.txt
javac -encoding UTF-8 -cp "lib\*" -d out @out\fontes.txt
if errorlevel 1 exit /b 1
echo Compilado em out\
