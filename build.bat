@echo off
setlocal enabledelayedexpansion

set "ROOT_DIR=%~dp0"
set "BUILD_DIR=%ROOT_DIR%build\classes"
set "DIST_DIR=%ROOT_DIR%dist"
set "JAR_NAME=HairMod_Jar1.0.jar"
set "JAD_NAME=HairMod_Jar1.0.jad"
set "JAR_PATH=%DIST_DIR%\%JAR_NAME%"
set "JAD_PATH=%DIST_DIR%\%JAD_NAME%"
set "SOURCES_LIST=%ROOT_DIR%build\sources.txt"

if exist "%BUILD_DIR%" rmdir /s /q "%BUILD_DIR%"
if exist "%DIST_DIR%" rmdir /s /q "%DIST_DIR%"
mkdir "%BUILD_DIR%"
mkdir "%DIST_DIR%"

echo [1/3] Compiling Java sources (target Java 8 bytecode for J2ME)...
(for /r "%ROOT_DIR%src" %%F in (*.java) do @echo %%F) > "%SOURCES_LIST%"

javac -source 1.8 -target 1.8 -encoding UTF-8 -Xlint:-options -cp "%ROOT_DIR%lib\midp_2.1.jar;%ROOT_DIR%lib\cldc_1.1.jar" -d "%BUILD_DIR%" @"%SOURCES_LIST%"
if errorlevel 1 (
    echo Compilation failed!
    exit /b 1
)

echo [2/3] Copying J2ME resources...
copy /y "%ROOT_DIR%icon.png" "%BUILD_DIR%\" >nul
copy /y "%ROOT_DIR%login_codes_generated.txt" "%BUILD_DIR%\" >nul
xcopy /e /i /q /y "%ROOT_DIR%myfont" "%BUILD_DIR%\myfont" >nul
xcopy /e /i /q /y "%ROOT_DIR%mymap" "%BUILD_DIR%\mymap" >nul
xcopy /e /i /q /y "%ROOT_DIR%x1" "%BUILD_DIR%\x1" >nul

echo [3/3] Packaging %JAR_NAME% and %JAD_NAME%...
jar cfm "%JAR_PATH%" "%ROOT_DIR%META-INF\MANIFEST.MF" -C "%BUILD_DIR%" .
if errorlevel 1 (
    echo Packaging JAR failed!
    exit /b 1
)

for %%A in ("%JAR_PATH%") do set "JAR_SIZE=%%~zA"
(
    echo MIDlet-1: DragonBoy,/icon.png,main.GameMidlet
    echo MIDlet-Jar-Size: %JAR_SIZE%
    echo MIDlet-Jar-URL: %JAR_NAME%
    echo MIDlet-Name: DragonBoy
    echo MIDlet-Vendor: Team
    echo MIDlet-Version: 2.5.2
    echo MicroEdition-Configuration: CLDC-1.1
    echo MicroEdition-Profile: MIDP-2.0
) > "%JAD_PATH%"

echo Done: %JAR_PATH% (%JAR_SIZE% bytes)
echo       %JAD_PATH%
endlocal
