@echo off
setlocal
set "PROJECT_DIR=%~dp0"
set "PROPERTIES=%PROJECT_DIR%gradle\wrapper\gradle-wrapper.properties"

if not exist "%PROPERTIES%" (
  echo Gradle configuration not found: "%PROPERTIES%" 1>&2
  exit /b 1
)

for /f "usebackq delims=" %%V in (`powershell -NoProfile -Command "$line = Get-Content -LiteralPath '%PROPERTIES%' ^| Where-Object { $_ -match '^distributionUrl=' } ^| Select-Object -First 1; if ($line) { $url = $line.Substring($line.IndexOf('=') + 1).Replace('\:', ':'); if ($url -match 'gradle-([0-9][0-9.]*)-bin\.zip') { $matches[1] } }"`) do set "VERSION=%%V"
if not defined VERSION (
  echo Could not determine Gradle version from gradle-wrapper.properties 1>&2
  exit /b 1
)

if "%GRADLE_USER_HOME%"=="" set "GRADLE_USER_HOME=%USERPROFILE%\.gradle"
set "BASE=%GRADLE_USER_HOME%\manual"
set "GRADLE_HOME=%BASE%\gradle-%VERSION%"

if not exist "%GRADLE_HOME%\bin\gradle.bat" (
  if not exist "%BASE%" mkdir "%BASE%"
  echo Gradle %VERSION% is not installed; downloading it now...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $urlLine = Get-Content -LiteralPath '%PROPERTIES%' ^| Where-Object { $_ -match '^distributionUrl=' } ^| Select-Object -First 1; $url = $urlLine.Substring($urlLine.IndexOf('=') + 1).Replace('\:', ':'); $zip = Join-Path '%BASE%' 'gradle-%VERSION%-bin.zip'; Invoke-WebRequest -Uri $url -OutFile $zip; Expand-Archive -LiteralPath $zip -DestinationPath '%BASE%' -Force"
  if errorlevel 1 exit /b 1
)

call "%GRADLE_HOME%\bin\gradle.bat" --project-dir "%PROJECT_DIR%" %*
exit /b %ERRORLEVEL%
