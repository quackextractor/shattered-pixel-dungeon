@echo off
setlocal
cd /d "%~dp0"
where python >nul 2>&1
if errorlevel 1 (
  echo [ERROR] Python 3 was not found on PATH.
  pause
  exit /b 1
)
python "%~dp0superintelligence\tools\opencode-sync\sync_opencode_server.py" %*
if errorlevel 1 (
  echo [ERROR] OpenCode sync failed. Read the output above.
  pause
  exit /b 1
)
echo [OK] OpenCode sync completed.
endlocal
