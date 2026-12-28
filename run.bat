@echo off
title Smart Inventory System

if not exist bin\Main.class (
    echo Compiling project...
    if not exist bin mkdir bin
    javac -encoding UTF-8 -cp "lib\mysql-connector-j-8.4.0.jar;src" -d bin src\*.java
)

echo Starting Smart Inventory System...
java -cp "lib\mysql-connector-j-8.4.0.jar;bin" Main

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Application exited with code %ERRORLEVEL%.
    pause
)
