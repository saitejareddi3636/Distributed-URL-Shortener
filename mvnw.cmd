@ECHO OFF
SETLOCAL ENABLEDELAYEDEXPANSION

SET BASE_DIR=%~dp0
SET WRAPPER_PROPERTIES=%BASE_DIR%\.mvn\wrapper\maven-wrapper.properties

IF NOT EXIST "%WRAPPER_PROPERTIES%" (
  ECHO Missing wrapper properties: %WRAPPER_PROPERTIES%
  EXIT /B 1
)

FOR /F "tokens=1,* delims==" %%A IN (%WRAPPER_PROPERTIES%) DO (
  IF "%%A"=="distributionUrl" SET DISTRIBUTION_URL=%%B
)

IF "%DISTRIBUTION_URL%"=="" (
  ECHO distributionUrl is missing in %WRAPPER_PROPERTIES%
  EXIT /B 1
)

FOR %%F IN ("%DISTRIBUTION_URL%") DO SET ARCHIVE_NAME=%%~nxF
SET WRAPPER_CACHE_DIR=%USERPROFILE%\.m2\wrapper\dists
SET ARCHIVE_PATH=%WRAPPER_CACHE_DIR%\%ARCHIVE_NAME%
SET MAVEN_DIR_NAME=%ARCHIVE_NAME:-bin.zip=%
SET MAVEN_HOME=%WRAPPER_CACHE_DIR%\%MAVEN_DIR_NAME%

IF NOT EXIST "%WRAPPER_CACHE_DIR%" mkdir "%WRAPPER_CACHE_DIR%"

IF NOT EXIST "%MAVEN_HOME%\bin\mvn.cmd" (
  IF NOT EXIST "%ARCHIVE_PATH%" (
    ECHO Downloading Maven distribution...
    powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -Uri '%DISTRIBUTION_URL%' -OutFile '%ARCHIVE_PATH%'"
  )

  ECHO Extracting Maven distribution...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -Path '%ARCHIVE_PATH%' -DestinationPath '%WRAPPER_CACHE_DIR%' -Force"
)

CALL "%MAVEN_HOME%\bin\mvn.cmd" %*
