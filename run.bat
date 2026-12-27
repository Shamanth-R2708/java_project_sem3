@echo off
rem Builds and starts Oota. Needs JDK 17 or newer; Maven is downloaded automatically the first time.
cd /d "%~dp0"
where java >nul 2>nul
if errorlevel 1 (
  echo Java was not found. Install it with this command, then open a new terminal and try again:
  echo   winget install EclipseAdoptium.Temurin.21.JDK
  pause
  exit /b 1
)
echo Starting Oota. When you see "Started OotaApplication", open http://localhost:8080
echo Press Ctrl+C here to stop it.
call "%~dp0mvnw.cmd" spring-boot:run
pause
