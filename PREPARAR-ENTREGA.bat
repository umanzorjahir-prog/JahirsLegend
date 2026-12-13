@echo off
REM ==========================================================
REM   JAHIR'S LEGEND - prepara la entrega antes de subirla a GitHub:
REM   copia las imagenes dentro del proyecto, compila, verifica y
REM   crea la carpeta "entrega" (JahirsLegend.exe con Java incluido).
REM ==========================================================
cd /d "%~dp0"
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\jugar.ps1" -Entrega
if errorlevel 1 (
    echo.
    pause
)
