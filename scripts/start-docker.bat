@echo off
setlocal
cd /d "%~dp0.."
where docker >nul 2>&1 || (echo Docker is required. Install Docker Desktop. & pause & exit /b 1)
docker compose up --build
if errorlevel 1 (echo Docker startup failed. Check Docker Desktop is running. & pause & exit /b 1)
