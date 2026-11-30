@echo off
setlocal
pushd "%~dp0" || exit /b 1
set "AUTH_DIR=%CD%\target\jdbc-auth"
set "AUTH_DLL=%AUTH_DIR%\mssql-jdbc_auth-12.10.2.x64.dll"

if not defined DB_URL (
    set "DB_URL=jdbc:sqlserver://localhost:1433;databaseName=DuLichLucNgan;integratedSecurity=true;encrypt=true;trustServerCertificate=true"
    set "DB_USERNAME="
    set "DB_PASSWORD="
)

echo "%DB_URL%" | findstr /I "integratedSecurity=true" >nul
if not errorlevel 1 (
    if not exist "%AUTH_DLL%" (
        call mvnw.cmd dependency:copy "-Dartifact=com.microsoft.sqlserver:mssql-jdbc_auth:12.10.2.x64:dll" "-DoutputDirectory=%AUTH_DIR%"
        if errorlevel 1 goto failed
        if not exist "%AUTH_DLL%" goto failed
    )
    set "PATH=%AUTH_DIR%;%PATH%"
)

call mvnw.cmd "-Dspring-boot.run.profiles=sqlserver" spring-boot:run
set "RUN_EXIT=%ERRORLEVEL%"
popd
exit /b %RUN_EXIT%

:failed
echo Cannot prepare SQL Server authentication DLL: "%AUTH_DLL%" 1>&2
popd
exit /b 1
