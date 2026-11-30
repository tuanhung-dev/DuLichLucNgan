@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"

echo ========================================================
echo   DONG GOI MA NGUON DU AN DU LICH LUC NGAN THANH ZIP
echo ========================================================
echo.
echo Dang nen ma nguon (tu dong bo qua thu muc target va file rac)...

set "ZIP_NAME=DuLichLucNgan_Full_SourceCode.zip"
set "DEST_PATH=%CD%\%ZIP_NAME%"

powershell -NoProfile -Command ^
  "$ProgressPreference = 'SilentlyContinue';" ^
  "$exclude = @('target', '.git', '*.log', '*.zip');" ^
  "$items = Get-ChildItem -Path . | Where-Object { $name = $_.Name; -not ($exclude | Where-Object { $name -like $_ }) };" ^
  "if (Test-Path '%DEST_PATH%') { Remove-Item -Force '%DEST_PATH%' };" ^
  "Compress-Archive -Path $items -DestinationPath '%DEST_PATH%' -CompressionLevel Optimal;"

if exist "%DEST_PATH%" (
    echo.
    echo ========================================================
    echo   THANH CONG! File ZIP da duoc tao tai:
    echo   %DEST_PATH%
    echo ========================================================
    echo Ban co the copy file ZIP nay sang may khac hoac tai len Google Drive.
) else (
    echo Co loi xay ra trong qua trinh nen file ZIP.
)

pause
