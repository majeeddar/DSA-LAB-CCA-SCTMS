@echo off
echo ====================================
echo  Smart City Traffic Management System
echo  Application Launcher
echo ====================================
echo.

REM Check if bin directory exists
if not exist "bin" (
    echo Error: 'bin' directory not found!
    echo Please run 'compile.bat' first to compile the project.
    echo.
    pause
    exit /b 1
)

echo Starting application...
echo.

REM Run the application
java -cp bin Launcher

pause
