@echo off
set VERSION=8.9
if "%GRADLE_USER_HOME%"=="" set GRADLE_USER_HOME=%USERPROFILE%\.gradle
set GH=%GRADLE_USER_HOME%\manual\gradle-%VERSION%
if not exist "%GH%\bin\gradle.bat" (
  if not exist "%GRADLE_USER_HOME%\manual" mkdir "%GRADLE_USER_HOME%\manual"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$u='https://services.gradle.org/distributions/gradle-%VERSION%-bin.zip'; $z='%GRADLE_USER_HOME%\manual\gradle-%VERSION%-bin.zip'; Invoke-WebRequest $u -OutFile $z; Expand-Archive -Force $z '%GRADLE_USER_HOME%\manual'"
)
call "%GH%\bin\gradle.bat" %*
