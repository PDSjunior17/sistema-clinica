@echo off
rem Preenche um banco de TESTE (teste_carga\clinica.db) com dados ficticios e mede tempos.
rem Uso: carga_demo.bat [pacientes] [medicos] [consultas]   (padrao: 1000 30 3000)
cd /d "%~dp0"
call build.bat
if errorlevel 1 exit /b 1
javac -encoding UTF-8 -cp "out;lib\*" -d out tools\CargaDemo.java
if errorlevel 1 exit /b 1
if not exist teste_carga mkdir teste_carga
cd teste_carga
java --enable-native-access=ALL-UNNAMED -cp "..\out;..\lib\*" CargaDemo %*
