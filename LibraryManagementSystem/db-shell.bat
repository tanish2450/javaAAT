@echo off
REM Opens the MongoDB shell (mongosh) already connected to library_db.
set TOOLS=%USERPROFILE%\tools
set MONGOD=%TOOLS%\mongodb-win32-x86_64-windows-8.0.4\bin\mongod.exe
set MONGOSH=%TOOLS%\mongosh-2.3.8-win32-x64\bin\mongosh.exe

tasklist /FI "IMAGENAME eq mongod.exe" | find /I "mongod.exe" >nul
if errorlevel 1 (
    echo Starting MongoDB on localhost:27017 ...
    if not exist "%TOOLS%\mongo-data" mkdir "%TOOLS%\mongo-data"
    start "MongoDB" /MIN "%MONGOD%" --dbpath "%TOOLS%\mongo-data" --port 27017 --bind_ip 127.0.0.1 --logpath "%TOOLS%\mongo-data\mongod.log"
    timeout /t 3 /nobreak >nul
)

title MongoDB shell - library_db
echo.
echo Try:  show collections
echo       db.books.find()
echo       db.members.find()
echo       db.transactions.find()
echo       exit
echo.
"%MONGOSH%" mongodb://localhost:27017/library_db
pause
