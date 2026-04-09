@echo off
echo ====================================
echo  Smart City Traffic Management System
echo  Compilation Script
echo ====================================
echo.

REM Create bin directory if it doesn't exist
if not exist "bin" mkdir bin

echo Compiling Java source files...
echo.

REM Compile all Java files
javac -d bin -encoding UTF-8 -sourcepath src src\Launcher.java src\console\ConsoleInterface.java src\gui\MainGUI.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ====================================
    echo  Compilation Successful!
    echo ====================================
    echo.
    echo Project compiled to 'bin' directory.
    echo Run 'run.bat' to start the application.
    echo.
) else (
    echo.
    echo ====================================
    echo  Compilation Failed!
    echo ====================================
    echo.
    echo Please check the error messages above.
    echo.
)

pause
