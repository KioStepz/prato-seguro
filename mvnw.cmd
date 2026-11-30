@echo off
@REM Maven Wrapper simplificado do Prato Seguro.
@REM Baixa o Apache Maven na primeira execucao (em %USERPROFILE%\.m2\wrapper) e repassa os argumentos.
setlocal
set "MVNW_VERSION=3.9.11"
set "MVNW_HOME=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MVNW_VERSION%"
set "MVNW_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MVNW_VERSION%/apache-maven-%MVNW_VERSION%-bin.zip"

if not defined JAVA_HOME for /d %%D in ("%ProgramFiles%\Eclipse Adoptium\jdk-21*") do set "JAVA_HOME=%%~fD"

if exist "%MVNW_HOME%\apache-maven-%MVNW_VERSION%\bin\mvn.cmd" goto run
echo Baixando Apache Maven %MVNW_VERSION% na primeira execucao...
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $d='%MVNW_HOME%'; New-Item -ItemType Directory -Force -Path $d | Out-Null; $z=Join-Path $d 'maven.zip'; [Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -UseBasicParsing -Uri '%MVNW_URL%' -OutFile $z; Expand-Archive -Force -Path $z -DestinationPath $d; Remove-Item $z"
if errorlevel 1 exit /b 1

:run
call "%MVNW_HOME%\apache-maven-%MVNW_VERSION%\bin\mvn.cmd" %*
exit /b %ERRORLEVEL%
