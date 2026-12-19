@echo off
REM One-click launcher: starts MongoDB (if not already running), builds if needed, runs the app.
set TOOLS=%USERPROFILE%\tools
set MONGOD=%TOOLS%\mongodb-win32-x86_64-windows-8.0.4\bin\mongod.exe
set MVN=%TOOLS%\apache-maven-3.9.9\bin\mvn.cmd
set JAR=%~dp0target\library-management-system-1.0-jar-with-dependencies.jar

tasklist /FI "IMAGENAME eq mongod.exe" | find /I "mongod.exe" >nul
if errorlevel 1 (
    echo Starting MongoDB on localhost:27017 ...
    if not exist "%TOOLS%\mongo-data" mkdir "%TOOLS%\mongo-data"
    start "MongoDB" /MIN "%MONGOD%" --dbpath "%TOOLS%\mongo-data" --port 27017 --bind_ip 127.0.0.1 --logpath "%TOOLS%\mongo-data\mongod.log"
    timeout /t 3 /nobreak >nul
)

if not exist "%JAR%" (
    pushd "%~dp0"
    call "%MVN%" -q -B package
    popd
)

java -jar "%JAR%"
