@echo off
SET JAVAC=javac
SET JAVA=java
SET SRC=src\main\java
SET OUT=out
SET LIB=lib\mysql-connector-j-9.5.0.jar
SET MAIN=com.university.aid.Main

if not exist "%OUT%" mkdir "%OUT%"

echo Compiling...
for /r "%SRC%" %%f in (*.java) do (
    %JAVAC% -cp "%LIB%" -d "%OUT%" "%%f"
    if errorlevel 1 ( echo Compile error on %%f & pause & exit /b 1 )
)

echo Launching...
%JAVA% -cp "%OUT%;%LIB%" %MAIN%
pause