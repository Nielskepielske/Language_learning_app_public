@echo off
setlocal enabledelayedexpansion

REM ==============================
REM App Configuration
REM ==============================
set APP_NAME=LanguageLearningApp
set MAIN_CLASS=com.final_app.Main
set MAIN_JAR=final_app-1.0-SNAPSHOT.jar
set ICON_PATH=src\main\resources\com\final_app\icons\appIcon_t.png
set JAVA_MODULES=java.base,java.logging,java.sql,java.naming,javafx.controls,javafx.fxml,javafx.media,jdk.zipfs

REM ==============================
REM Detect JAVA_HOME
REM ==============================
echo Checking for JAVA_HOME environment variable...
if not defined JAVA_HOME (
    echo JAVA_HOME not set. Attempting to locate JDK...
    
    set "TEMP_JAVAC_PATH="
    for /f "delims=" %%j in ('where javac 2^>nul') do (
        set "TEMP_JAVAC_PATH=%%j"
    )

    if defined TEMP_JAVAC_PATH (
        set "JAVAC_PATH=!TEMP_JAVAC_PATH!"
        goto foundJavac
    )

    set "TEMP_JAVA_BIN="
    for /f "delims=" %%i in ('where java 2^>nul') do (
        set "TEMP_JAVA_BIN=%%i"
    )

    if defined TEMP_JAVA_BIN (
        set "JAVA_BIN=!TEMP_JAVA_BIN!"
        goto foundJava
    )

    echo ERROR: Neither javac.exe nor java.exe found in PATH. Please install a JDK or set JAVA_HOME.
    exit /b 1

    :foundJavac
    REM If javac.exe is found, JAVA_HOME is two directories up from javac.exe
    set "tempPath="
    for %%f in ("%JAVAC_PATH%") do set "tempPath=%%~dpf" REM e.g., C:\Program Files\Java\jdk-21\bin\
    for %%f in ("!tempPath!") do set "JAVA_HOME=%%~dpf" REM e.g., C:\Program Files\Java\jdk-21\
    
    REM Remove trailing backslash if present (%%~dpf always leaves one for directories)
    if "!JAVA_HOME:~-1!" == "\" set "JAVA_HOME=!JAVA_HOME:~0,-1!"

    echo Detected JAVA_HOME from javac.exe: %JAVA_HOME%
    goto continueScript
    
    :foundJava
    REM If java.exe is found, JAVA_HOME is two directories up from java.exe
    set "tempPath="
    for %%f in ("%JAVA_BIN%") do set "tempPath=%%~dpf" REM e.g., C:\Program Files\Java\jdk-21\bin\
    for %%f in ("!tempPath!") do set "JAVA_HOME=%%~dpf" REM e.g., C:\Program Files\Java\jdk-21\

    if "!JAVA_HOME:~-1!" == "\" set "JAVA_HOME=!JAVA_HOME:~0,-1!"

    echo Detected JAVA_HOME from java.exe: %JAVA_HOME%
    goto continueScript

) else (
    echo Using JAVA_HOME=%JAVA_HOME%
)

:continueScript

REM Verify if the detected/set JAVA_HOME is a valid JDK
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo ERROR: JAVA_HOME ("%JAVA_HOME%") does not appear to be a valid JDK installation (java.exe not found in bin).
    exit /b 1
)
if not exist "%JAVA_HOME%\bin\jlink.exe" (
    echo WARNING: jlink.exe not found in "%JAVA_HOME%\bin\". Make sure this is a full JDK, not just a JRE.
) else (
    echo jlink.exe found in "%JAVA_HOME%\bin\".
)

REM ==============================
REM Detect JMODS
REM ==============================
set "JMODS_PATH=%JAVA_HOME%\jmods"
if not exist "%JMODS_PATH%" (
    echo ERROR: Could not find jmods in "%JAVA_HOME%". This usually means JAVA_HOME is not pointing to a JDK.
    exit /b 1
)
echo Found JMODS = %JMODS_PATH%

REM ==============================
REM Detect JavaFX jmods
REM ==============================
set JAVAFX_JMODS=
set JAVA_MAJOR_VERSION=

REM --- Extract Java Major Version ---
for /f "tokens=2 delims= " %%v in ('"%JAVA_HOME%\bin\java.exe" -version 2^>^&1 ^| findstr /b "java version"') do (
    for /f "tokens=1 delims=." %%x in ("%%v") do (
        set "JAVA_MAJOR_VERSION=%%x"
    )
)
if not defined JAVA_MAJOR_VERSION (
    echo ERROR: Could not determine Java major version from "%JAVA_HOME%\bin\java.exe".
    exit /b 1
)
echo Detected Java major version: %JAVA_MAJOR_VERSION%

REM Potential JavaFX SDK paths
REM The %~dp0 extracts the drive and path of the batch file itself.
set "FX_SDK_SEARCH_PATHS="
set "FX_SDK_SEARCH_PATHS=!FX_SDK_SEARCH_PATHS! "%~dp0\javafx-sdk-*\lib""
set "FX_SDK_SEARCH_PATHS=!FX_SDK_SEARCH_PATHS! "C:\javafx-sdk-*\lib""
set "FX_SDK_SEARCH_PATHS=!FX_SDK_SEARCH_PATHS! "C:\Program Files\Java\javafx-sdk-*\lib""
set "FX_SDK_SEARCH_PATHS=!FX_SDK_SEARCH_PATHS! "C:\Program Files (x86)\Java\javafx-sdk-*\lib""

for %%s in (!FX_SDK_SEARCH_PATHS!) do (
    if exist "%%s" (
        REM Extract the SDK folder name (e.g., javafx-sdk-21.0.8) from the path %%s
        set "SDK_FOLDER_NAME="
        for %%f in ("%%s") do (
            set "SDK_FOLDER_NAME=%%~nf"     REM Get the last folder name (e.g. "lib")
            if /i "!SDK_FOLDER_NAME!" equ "lib" (
                 for %%g in ("%%~dpf") do (
                     set "SDK_FOLDER_NAME=%%~nxg" REM Get parent folder name (e.g. "javafx-sdk-21.0.8")
                 )
            )
        )

        if defined SDK_FOLDER_NAME (
            REM Extract the major version from SDK_FOLDER_NAME (e.g., from javafx-sdk-21.0.8 -> 21)
            REM This relies on the format "javafx-sdk-MAJOR.MINOR.PATCH" or similar
            for /f "tokens=3 delims=-." %%v in ("!SDK_FOLDER_NAME!") do (
                if "%%v" equ "!JAVA_MAJOR_VERSION!" (
                    set "JAVAFX_JMODS=%%s"
                    goto foundJavaFXJmods
                )
            )
        )
    )
)

:foundJavaFXJmods
if "%JAVAFX_JMODS%"=="" (
    echo ERROR: Could not find JavaFX jmods compatible with Java %JAVA_MAJOR_VERSION%.
    echo Please ensure your JavaFX SDK is in a standard location (e.g., C:\javafx-sdk-^<version^>\lib)
    echo or defined via JAVAFX_JMODS environment variable.
    exit /b 1
)

echo Using JavaFX jmods at "%JAVAFX_JMODS%"

REM ==============================
REM Step 1: Build custom runtime
REM ==============================
echo Building custom runtime image...
"%JAVA_HOME%\bin\jlink.exe" ^
  --module-path "%JMODS_PATH%;%JAVAFX_JMODS%" ^
  --add-modules %JAVA_MODULES% ^
  --output target\%APP_NAME%-runtime ^
  --strip-debug ^
  --compress=2 ^
  --no-header-files ^
  --no-man-pages

if errorlevel 1 (
    echo ERROR: jlink failed.
    exit /b 1
)

REM ==============================
REM Step 2: Package installer
REM ==============================
echo Packaging %APP_NAME% into installer...
"%JAVA_HOME%\bin\jpackage.exe" ^
  --name %APP_NAME% ^
  --input target ^
  --main-jar %MAIN_JAR% ^
  --main-class %MAIN_CLASS% ^
  --type msi ^
  --icon %ICON_PATH% ^
  --runtime-image target\%APP_NAME%-runtime ^
  --java-options "--enable-preview --enable-native-access=javafx.graphics"

if errorlevel 1 (
    echo ERROR: jpackage failed.
    exit /b 1
)

echo Done! Find your installer in target\
endlocal
