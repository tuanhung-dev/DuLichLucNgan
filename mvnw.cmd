@echo off
setlocal
set "JAVA_CMD=java.exe"
if defined JAVA_HOME set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
pushd "%~dp0" || exit /b 1
set "WRAPPER_DIR=%CD%\.mvn\wrapper"
set "WRAPPER_JAR=%WRAPPER_DIR%\maven-wrapper.jar"

if exist "%WRAPPER_JAR%" goto run
"%JAVA_CMD%" "%WRAPPER_DIR%\DownloadMavenWrapper.java" "%WRAPPER_DIR%"
if errorlevel 1 goto failed

:run
"%JAVA_CMD%" "-Dmaven.multiModuleProjectDirectory=%CD%" -cp "%WRAPPER_JAR%" org.apache.maven.wrapper.MavenWrapperMain %*
set "RUN_EXIT=%ERRORLEVEL%"
popd
exit /b %RUN_EXIT%

:failed
set "RUN_EXIT=%ERRORLEVEL%"
popd
exit /b %RUN_EXIT%
