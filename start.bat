@echo off
cd %~dp0
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build-and-run.ps1"
pause