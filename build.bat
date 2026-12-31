@echo off
chcp 65001 >nul
cd /d "%~dp0"
echo Сборка мода. Первый раз это может занять 10-20 минут, нужен интернет.
call gradlew.bat build
if errorlevel 1 (
  echo.
  echo ОШИБКА. Скопируйте текст выше и пришлите его.
) else (
  echo.
  echo ГОТОВО: build\libs\mechmod-1.0.0.jar
  explorer build\libs
)
pause
