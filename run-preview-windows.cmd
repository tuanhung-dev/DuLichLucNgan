@echo off
setlocal
cd /d "%~dp0"
where java >nul 2>nul
if errorlevel 1 (
    echo Can cai Java 17 tro len de chay Du Lich Luc Ngan.
    pause
    exit /b 1
)
if not exist "target\DuLichLucNgan.jar" (
    echo Khong tim thay target\DuLichLucNgan.jar. Hay giai nen day du goi du an.
    pause
    exit /b 1
)
if not defined SERVER_PORT set "SERVER_PORT=8080"
echo Mo http://localhost:%SERVER_PORT%/ sau khi Spring Boot khoi dong.
java -jar "target\DuLichLucNgan.jar" --spring.profiles.active=preview
set "APP_EXIT=%ERRORLEVEL%"
if not "%APP_EXIT%"=="0" pause
exit /b %APP_EXIT%
