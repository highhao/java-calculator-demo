@echo off
setlocal
cd /d "%~dp0.."
docker compose down
if errorlevel 1 (echo Docker shutdown failed. & pause & exit /b 1)
pause
