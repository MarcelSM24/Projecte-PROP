@echo off
REM Script per compilar tots els drivers del projecte

echo Compilant drivers del projecte GestioEnquestes...
call gradlew.bat compileJava

if %ERRORLEVEL% EQU 0 (
    echo Compilacio completada amb exit.
    echo Les classes compilades es troben a: build\classes\java\main
) else (
    echo Error en la compilacio.
    exit /b 1
)

