@echo off
:: compile_and_run.bat — Windows
:: Requires Java 17+

echo ========================================
echo   Compiling Banking Management System  
echo ========================================

if not exist out mkdir out

:: Collect and compile all sources
for /r src %%f in (*.java) do set SOURCES=!SOURCES! "%%f"
javac -d out -sourcepath src src\Main.java

echo   Compilation successful!
echo.
echo   Starting application...
echo.

java -cp out Main
pause
