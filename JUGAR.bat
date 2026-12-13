@echo off
REM ==========================================================
REM   JAHIR'S LEGEND - doble clic aqui para instalar y jugar
REM ==========================================================
cd /d "%~dp0"
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\jugar.ps1"
if errorlevel 1 (
    echo.
    pause
)
