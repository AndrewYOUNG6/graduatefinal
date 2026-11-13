@echo off
cd /d "%~dp0.."
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0start-admin.ps1" %*
set "EXIT_CODE=%ERRORLEVEL%"
echo.
if "%EXIT_CODE%"=="0" (
  echo Admin system is running at http://127.0.0.1:5173
  start "" "http://127.0.0.1:5173"
) else (
  echo Startup failed. Check the error above and .runtime\admin logs.
)
echo Press any key to close this window. The services will keep running.
pause >nul
exit /b %EXIT_CODE%
