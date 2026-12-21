
@echo off
cd /d "%~dp0"

"C:\Users\user\.jdks\openjdk-17.0.2\bin\java.exe" --module-path "target\lib" --add-modules javafx.controls -cp "target\CRUDManager-1.0-SNAPSHOT.jar;target\lib\sqlite-jdbc-3.49.1.0.jar" com.crudmanager.MainApp

pause
