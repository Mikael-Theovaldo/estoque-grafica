@echo off
cd /d "%~dp0"
if not exist target\estoque-grafica-1.0.0.jar call mvn -DskipTests package
if not exist target\estoque-grafica-1.0.0.jar (echo Falha ao compilar. & pause & exit /b 1)
start "" javaw -jar target\estoque-grafica-1.0.0.jar
