@echo off
cd %~dp0
powershell -ExecutionPolicy Bypass -Command ".\build-and-run.ps1"
pause