@echo off
cd /d "%~dp0"
if exist "StarRift.jar" (
    java -jar "StarRift.jar"
) else (
    if not exist "target\classes" mkdir "target\classes"
    javac --release 17 -d target\classes -sourcepath src\main\java src\main\java\rift\Desktop.java
    if errorlevel 1 goto failed
    java -cp target\classes rift.Desktop
)
if not errorlevel 1 exit /b
:failed
echo Please use Java 17 or newer. Building from source requires a JDK.
pause
