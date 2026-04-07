@REM Apache Maven Wrapper — tải Maven 3.9.9 từ Maven Central lần đầu chạy
@echo off
setlocal
cd /d "%~dp0"
set "WRAPPER_JAR=%CD%\.mvn\wrapper\maven-wrapper.jar"
if not exist "%WRAPPER_JAR%" (
  echo Thieu .mvn\wrapper\maven-wrapper.jar
  exit /b 1
)
java -classpath "%WRAPPER_JAR%" "-Dmaven.multiModuleProjectDirectory=%CD%" org.apache.maven.wrapper.MavenWrapperMain %*
exit /b %ERRORLEVEL%
