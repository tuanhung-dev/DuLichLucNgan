@echo off
chcp 65001 >nul
setlocal
pushd "%~dp0" || exit /b 1

echo ========================================================
echo   KHOI DONG DU LICH LUC NGAN - CHAY TEN MIEN CONG 80
echo ========================================================
echo.
echo Luu y: De chay duoc tren cong 80 (khong can go :8080 tren trinh duyet),
echo ban can chay file nay bang quyen Administrator (Run as administrator).
echo.

set "SERVER_PORT=80"

if not defined DB_URL (
    set "DB_URL=jdbc:sqlserver://localhost:1433;databaseName=DuLichLucNgan;integratedSecurity=true;encrypt=true;trustServerCertificate=true"
    set "DB_USERNAME="
    set "DB_PASSWORD="
)

echo Dang khoi dong ung dung tai http://dulichlucngan.vn (hoac http://localhost) ...
echo.

call mvnw.cmd "-Dspring-boot.run.profiles=sqlserver" spring-boot:run
set "RUN_EXIT=%ERRORLEVEL%"
popd
exit /b %RUN_EXIT%
